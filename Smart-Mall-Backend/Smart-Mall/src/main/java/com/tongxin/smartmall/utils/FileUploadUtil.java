package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.common.constants.UtilsExMessages;
import com.tongxin.smartmall.utils.config.FileUploadConfig;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Title: FileUploadUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/25 16:34
 * @Description: 通用文件上传工具类
 *	支持 MultipartFile 上传
 *	支持远程 URL 下载并保存
 *	支持自定义文件名生成策略（默认 UUID）
 *	支持文件类型白名单校验
 *	线程安全
 */
@Slf4j
@Component
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FileUploadUtil {

	// 默认上传路径
	private static String DEFAULT_UPLOAD_DIR;

	// ========== 全局最大文件大小（优先读取配置文件，默认5MB） ==========
	private static long GLOBAL_MAX_FILE_SIZE = FileUploadConfig.DEFAULT_MAX_FILE_SIZE;

	@Value("${file.upload-dir}")
	public void setDefaultUploadDir(String uploadsDir){
		DEFAULT_UPLOAD_DIR = uploadsDir;
	}

	// 从配置文件注入全局最大文件大小（单位：MB）
	@Value("${file.max-file-size}")
	public void setGlobalMaxFileSize(long maxSizeInMb) {
		GLOBAL_MAX_FILE_SIZE = maxSizeInMb * FileUploadConfig.BYTES_PER_MB;
	}

	/**
	 * 文件名生成策略接口
	 */
	@FunctionalInterface
	public interface FileNameGenerator {
		String generate(String originalFilename);
	}

	/**
	 * 提取文件扩展名（含点号，小写），若无则返回空字符串
	 */
	private static String extractExtension(String originalFilename) {
		if (StringUtils.hasText(originalFilename)) {
			int lastDot = originalFilename.lastIndexOf('.');
			if (lastDot > 0 && lastDot < originalFilename.length() - 1) {
				return originalFilename.substring(lastDot).toLowerCase();
			}
		}
		return "";
	}

	/**
	 * 默认文件名生成器：UUID + 原扩展名
	 */
	public static final FileNameGenerator DEFAULT_NAME_GENERATOR = originalFilename -> {
		String ext = extractExtension(originalFilename);
		return UUID.randomUUID().toString().replace("-", "") + ext;
	};

	/**
	 * 时间戳文件名生成器：时间戳 + 原扩展名
	 */
	public static final FileNameGenerator TIMESTAMP_NAME_GENERATOR = originalFilename -> {
		String ext = extractExtension(originalFilename);
		return System.currentTimeMillis() + ext;
	};

	/**
	 * 纯 UUID 文件名生成器：仅 UUID，不带任何扩展名
	 */
	public static final FileNameGenerator PURE_UUID_NAME_GENERATOR = originalFilename ->
			UUID.randomUUID().toString().replace("-", "");

	/**
	 * 纯时间戳文件名生成器：仅时间戳，不带任何扩展名
	 */
	public static final FileNameGenerator PURE_TIMESTAMP_NAME_GENERATOR = originalFilename ->
			String.valueOf(System.currentTimeMillis());

	// ========== 文件大小校验辅助方法 ==========
	/**
	 * 校验文件大小是否超出限制
	 * @param fileSize 文件大小（字节）
	 * @param maxSize  最大允许大小（字节）
	 */
	private static void validateFileSize(long fileSize, long maxSize) {
		if (fileSize > maxSize) {
			// 转换为MB便于展示
			double fileSizeMb = (double) fileSize / FileUploadConfig.BYTES_PER_MB;
			double maxSizeMb = (double) maxSize / FileUploadConfig.BYTES_PER_MB;
			String message = MessageFormat.format(UtilsExMessages.FILE_SIZE_EXCEEDS_LIMIT,
					String.format("%.1f", maxSizeMb), String.format("%.1f", fileSizeMb));
			throw new IllegalArgumentException(message);
		}
	}

	/**
	 * 校验远程文件大小（通过Content-Length）
	 */
	private static void validateRemoteFileSize(HttpURLConnection connection, long maxSize) {
		long contentLength = connection.getContentLengthLong();
		// Content-Length 为-1表示无法获取，（暂考虑）抛异常
		if (contentLength > 0 && contentLength > maxSize) {
			double fileSizeMb = (double) contentLength / FileUploadConfig.BYTES_PER_MB;
			double maxSizeMb = (double) maxSize / FileUploadConfig.BYTES_PER_MB;
			String message = MessageFormat.format(UtilsExMessages.REMOTE_FILE_SIZE_EXCEEDS_LIMIT,
					String.format("%.1f", maxSizeMb), String.format("%.1f", fileSizeMb));
			throw new IllegalArgumentException(message);
		}
	}

	/**
	 * 上传单个 MultipartFile 到指定目录
	 * @param file           上传的文件
	 * @param uploadDir      保存目录（绝对路径或相对于项目根目录）
	 * @param allowedTypes   允许的 MIME 类型集合（null 表示不限制）
	 * @param nameGenerator  文件名生成策略
	 * @param maxFileSize    单个文件最大大小（字节，传0则使用全局配置）
	 * @return 保存后的相对路径（如 "uploads/abc123.png"）
	 */
	public static String uploadFile(
			MultipartFile file,
			String uploadDir,
			Set<String> allowedTypes,
			FileNameGenerator nameGenerator,
			long maxFileSize) {

		validateFile(file);
		validateUploadDir(uploadDir);

		// 确定最终的最大文件大小（自定义值>0则用自定义，否则用全局配置）
		long finalMaxSize = maxFileSize > 0 ? maxFileSize : GLOBAL_MAX_FILE_SIZE;
		// 校验文件大小
		validateFileSize(file.getSize(), finalMaxSize);

		// 校验文件类型
		if (allowedTypes != null && !allowedTypes.isEmpty()) {
			String contentType = file.getContentType();
			if (!allowedTypes.contains(contentType)) {
				throw new IllegalArgumentException(UtilsExMessages
						.UNSUPPORTED_FILE_TYPE + contentType);
			}
		}

		String filename = nameGenerator.generate(file.getOriginalFilename());
		Path filePath = Paths.get(uploadDir, filename);

		try {
			Files.createDirectories(filePath.getParent());
			file.transferTo(filePath.toFile());
			return filePath.toString().replace(File.separator, "/");
		} catch (IOException e) {
			throw new RuntimeException(UtilsExMessages
					.FAILED_TO_SAVE_THE_FILE + e.getMessage(), e);
		}
	}

	// 重载，默认使用全局配置
	public static String uploadFile(
			MultipartFile file,
			String uploadDir,
			Set<String> allowedTypes,
			FileNameGenerator nameGenerator) {
		// 调用新增的方法，传入0表示使用全局大小配置
		return uploadFile(file, uploadDir, allowedTypes, nameGenerator, 0);
	}

	/**
	 * 上传文件并返回 Web 相对路径（如 /upload/icon/123.png）
	 * @param file           上传的文件
	 * @param pathSegments   路径片段（如 {"upload", "icon"}）
	 * @param allowedTypes   允许的 MIME 类型
	 * @param nameGenerator  文件名生成策略
	 * @return Web 相对路径字符串
	 * @throws IOException 上传或创建目录失败时抛出
	 */
	public static String uploadFileReturnWebPath(
			MultipartFile file,
			String[] pathSegments,
			Set<String> allowedTypes,
			FileNameGenerator nameGenerator) throws IOException {

		if (pathSegments == null || pathSegments.length == 0) {
			throw new IllegalArgumentException(UtilsExMessages.PATH_STRING_IS_EMPTY);
		}

		// 确保物理目录存在
		String physicalDir = PathUtil.getOrCreatePathAsString(pathSegments);

		// 上传文件，获取绝对路径
		String absolutePath = uploadFile(file, physicalDir, allowedTypes, nameGenerator, 0);

		// 构造 Web 路径
		String filename = new File(absolutePath).getName();
		return "/" + String.join("/", pathSegments) + "/" + filename;
	}

	/**
	 * 上传多个文件并返回对应的 Web 相对路径列表（如 ["/upload/icon/123.png", "/upload/icon/456.jpg"]）
	 * @param files          上传的文件列表
	 * @param pathSegments   路径片段（如 {"upload", "icon"}），所有文件保存在同一目录
	 * @param allowedTypes   允许的 MIME 类型集合
	 * @param nameGenerator  文件名生成策略（每个文件独立生成）
	 * @return Web 相对路径字符串列表，顺序与输入文件列表一致
	 * @throws IOException 上传或创建目录失败时抛出
	 */
	public static List<String> uploadFilesReturnWebPath(
			List<MultipartFile> files,
			String[] pathSegments,
			Set<String> allowedTypes,
			FileNameGenerator nameGenerator) throws IOException {

		if (files == null || files.isEmpty()) {
			return Collections.emptyList();
		}

		if (pathSegments == null || pathSegments.length == 0) {
			throw new IllegalArgumentException(UtilsExMessages.PATH_STRING_IS_EMPTY);
		}

		// 确保物理目录存在（只需创建一次）
		String physicalDir = PathUtil.getOrCreatePathAsString(pathSegments);

		// 逐个上传并构造 Web 路径
		List<String> webPaths = new ArrayList<>(files.size());
		for (MultipartFile file : files) {
			if (file == null || file.isEmpty()) {
				// 跳过空文件（暂不考虑抛异常）
				log.warn("上传文件为空：{}", file);
				continue;
			}

			String absolutePath = uploadFile(file, physicalDir, allowedTypes, nameGenerator, 0);
			String filename = new File(absolutePath).getName();
			String webPath = "/" + String.join("/", pathSegments) + "/" + filename;
			webPaths.add(webPath);
		}

		return webPaths;
	}

	/**
	 * 上传多个 MultipartFile（支持批量上传的大小限制）
	 */
	public static List<String> uploadFiles(
			List<MultipartFile> files,
			String uploadDir,
			Set<String> allowedTypes,
			FileNameGenerator nameGenerator,
			long maxFileSize) {

		if (files == null || files.isEmpty()) {
			return Collections.emptyList();
		}
		return files.stream()
				.map(file -> uploadFile(file, uploadDir, allowedTypes, nameGenerator, maxFileSize))
				.collect(Collectors.toList());
	}

	// 重载，默认使用全局配置
	public static List<String> uploadFiles(
			List<MultipartFile> files,
			String uploadDir,
			Set<String> allowedTypes,
			FileNameGenerator nameGenerator) {
		return uploadFiles(files, uploadDir, allowedTypes, nameGenerator, 0);
	}

	/**
	 * 从远程 URL 下载文件并保存
	 * @param fileUrl        远程文件 URL（如 https://example.com/image.jpg）
	 * @param uploadDir      保存目录
	 * @param allowedTypes   允许的 MIME 类型（可选）
	 * @param nameGenerator  文件名生成策略
	 * @param maxFileSize	 文件大小限制
	 * @return 保存后的相对路径
	 */
	public static String downloadAndSaveFile(
			String fileUrl,
			String uploadDir,
			Set<String> allowedTypes,
			FileNameGenerator nameGenerator,
			long maxFileSize) { // 新增：远程文件大小限制

		if (!StringUtils.hasText(fileUrl)) {
			throw new IllegalArgumentException(UtilsExMessages
					.FILE_URL_CANNOT_BE_EMPTY);
		}

		validateUploadDir(uploadDir);

		try {
			URL url = new URI(fileUrl).toURL();
			HttpURLConnection connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod(FileUploadConfig.DOWNLOAD_METHOD);
			connection.setConnectTimeout(FileUploadConfig.CONNECT_TIMEOUT);
			connection.setReadTimeout(FileUploadConfig.READ_TIMEOUT);

			// 校验远程文件大小
			long finalMaxSize = maxFileSize > 0 ? maxFileSize : GLOBAL_MAX_FILE_SIZE;
			validateRemoteFileSize(connection, finalMaxSize);

			String contentType = connection.getContentType();
			if (allowedTypes != null && !allowedTypes.isEmpty()) {
				if (contentType == null || !allowedTypes.contains(contentType)) {
					throw new IllegalArgumentException(UtilsExMessages
							.UNSUPPORTED_REMOTE_FILE_TYPE + contentType);
				}
			}

			// 推断原始文件名（从 URL 或 Content-Disposition）
			String originalFilename = extractFilenameFromUrl(fileUrl, connection);

			String filename = nameGenerator.generate(originalFilename);
			Path filePath = Paths.get(uploadDir, filename);

			Files.createDirectories(filePath.getParent());
			try (InputStream in = connection.getInputStream();
				 FileOutputStream out = new FileOutputStream(filePath.toFile())) {
				byte[] buffer = new byte[FileUploadConfig.BUFFER_SIZE];
				int bytesRead;
				while ((bytesRead = in.read(buffer)) != -1) {
					out.write(buffer, 0, bytesRead);
				}
			}

			return filePath.toString().replace(File.separator, "/");
		} catch (Exception e) {
			throw new RuntimeException(UtilsExMessages
					.REMOTE_FILE_DOWNLOAD_FAILED + e.getMessage(), e);
		}
	}

	// 重载，默认使用全局配置
	public static String downloadAndSaveFile(
			String fileUrl,
			String uploadDir,
			Set<String> allowedTypes,
			FileNameGenerator nameGenerator) {
		return downloadAndSaveFile(fileUrl, uploadDir, allowedTypes, nameGenerator, 0);
	}

	/**
	 * 删除单个文件（支持 Web 相对路径/物理绝对路径）
	 * @param filePath  文件路径（如 "/upload/icon/123.png" 或 "D:/uploads/icon/123.png"）
	 * @return boolean  删除成功返回true，文件不存在返回false（不抛异常）
	 */
	public static boolean deleteFile(String filePath) {
		// 空路径校验
		if (!StringUtils.hasText(filePath)) {
			log.warn(UtilsExMessages.FILE_PATH_CANNOT_BE_EMPTY);
			return false;
		}

		// 转换 Web 路径为物理路径
		String physicalPath = filePath.startsWith("/") ? webPathToPhysicalPath(filePath) : filePath;
		Path path = Paths.get(physicalPath);

		// 校验文件是否存在
		if (!Files.exists(path)) {
			log.warn("删除文件失败：文件不存在，路径={}", physicalPath);
			return false;
		}

		// 校验是否是文件（避免删除目录）
		if (!Files.isRegularFile(path)) {
			log.error("删除文件失败：路径不是文件，路径={}", physicalPath);
			throw new IllegalArgumentException(UtilsExMessages.PATH_IS_NOT_A_FILE + physicalPath);
		}

		// 执行删除
		try {
			Files.delete(path);
			log.info("删除文件成功：{}", physicalPath);
			return true;
		} catch (IOException e) {
			log.error("删除文件失败：路径={}，原因={}", physicalPath, e.getMessage(), e);
			throw new RuntimeException(UtilsExMessages.FAILED_TO_DELETE_THE_FILE + e.getMessage(), e);
		}
	}

	/**
	 * 批量删除文件（支持 Web 路径/物理路径）
	 * @param filePaths 文件路径列表
	 * @return Map<String, Boolean>  每个文件的删除结果（key=路径，value=是否成功）
	 */
	public static Map<String, Boolean> deleteFiles(List<String> filePaths) {
		if (filePaths == null || filePaths.isEmpty()) {
			log.warn(UtilsExMessages.FILE_PATH_LIST_IS_EMPTY);
			return Collections.emptyMap();
		}

		Map<String, Boolean> resultMap = new HashMap<>(filePaths.size());
		for (String filePath : filePaths) {
			try {
				boolean success = deleteFile(filePath);
				resultMap.put(filePath, success);
			} catch (Exception e) {
				log.error("批量删除文件失败：路径={}，原因={}", filePath, e.getMessage());
				resultMap.put(filePath, false);
			}
		}
		return resultMap;
	}

	/**
	 * Web 相对路径转换为物理绝对路径（核心辅助方法）
	 * 示例："/upload/icon/123.png" → "D:/project/uploads/upload/icon/123.png"
	 * @param webPath Web 路径（以/开头）
	 * @return 物理绝对路径
	 */
	private static String webPathToPhysicalPath(String webPath) {
		// 移除 Web 路径开头的/，拼接默认上传根目录
		String relativePath = webPath.startsWith("/") ? webPath.substring(1) : webPath;
		Path physicalPath = Paths.get(DEFAULT_UPLOAD_DIR, relativePath);
		return physicalPath.toAbsolutePath().toString();
	}

	/**
	 * 强制删除文件（忽略文件不存在，直接抛异常）
	 * @param filePath 文件路径
	 */
	public static void forceDeleteFile(String filePath) {
		boolean deleted = deleteFile(filePath);
		if (!deleted) {
			throw new RuntimeException(UtilsExMessages.FAILED_TO_DELETE_THE_FILE + filePath);
		}
	}

	// --- 辅助方法 ---

	private static void validateFile(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException(UtilsExMessages
					.UPLOAD_FILE_IS_EMPTY);
		}
		if (file.getSize() == 0) {
			throw new IllegalArgumentException(UtilsExMessages
					.UPLOAD_FILE_IS_EMPTY);
		}
	}

	private static void validateUploadDir(String uploadDir) {
		if (!StringUtils.hasText(uploadDir)) {
			throw new IllegalArgumentException(UtilsExMessages
					.UPLOAD_DIRECTORY_CANNOT_BE_EMPTY);
		}
	}

	private static String extractFilenameFromUrl(String url, HttpURLConnection connection) throws MalformedURLException, URISyntaxException {
		// 尝试从 Content-Disposition 获取
		String disposition = connection.getHeaderField(FileUploadConfig.FILE_HEADER_FIELD);
		if (disposition != null && disposition.contains(FileUploadConfig.FILENAME_HEAD)) {
			return disposition.split(FileUploadConfig.FILENAME_HEAD)[1].replace("\"", "");
		}
		// 否则从 URL 路径提取
		String path = new URI(url).getPath();
		int lastSlash = path.lastIndexOf('/');
		if (lastSlash >= 0 && lastSlash < path.length() - 1) {
			return path.substring(lastSlash + 1);
		}
		return FileUploadConfig.DOWNLOADED_FILE;
	}

	// --- 快捷方法（使用默认配置，自动应用大小限制）---
	// 默认路径上传图片
	public static String defaultUploadImage(MultipartFile file) {
		// 图片使用单独的大小限制（2MB）
		return uploadFile(file, DEFAULT_UPLOAD_DIR,
				FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
				DEFAULT_NAME_GENERATOR,
				FileUploadConfig.DEFAULT_MAX_IMAGE_SIZE);
	}

	// 上传图片（自定义目录，使用图片默认大小限制）
	public static String uploadImage(MultipartFile file, String uploadDir) {
		return uploadFile(file, uploadDir,
				FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
				DEFAULT_NAME_GENERATOR,
				FileUploadConfig.DEFAULT_MAX_IMAGE_SIZE);
	}

	// 批量上传图片
	public static List<String> uploadImages(List<MultipartFile> files, String uploadDir) {
		return uploadFiles(files, uploadDir,
				FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
				DEFAULT_NAME_GENERATOR,
				FileUploadConfig.DEFAULT_MAX_IMAGE_SIZE);
	}

	// 上传文件（使用全局大小限制）
	public static String uploadFile(MultipartFile file, String uploadDir) {
		return uploadFile(file, uploadDir,
				FileUploadConfig.DEFAULT_ALLOWED_FILE_TYPES,
				DEFAULT_NAME_GENERATOR,
				0); // 0表示使用全局配置
	}

	// 下载图片（使用图片大小限制）
	public static String downloadImage(String imageUrl, String uploadDir) {
		return downloadAndSaveFile(imageUrl, uploadDir,
				FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
				DEFAULT_NAME_GENERATOR,
				FileUploadConfig.DEFAULT_MAX_IMAGE_SIZE);
	}

	// 下载文件（使用全局大小限制）
	public static String downloadFile(String fileUrl, String uploadDir) {
		return downloadAndSaveFile(fileUrl, uploadDir,
				FileUploadConfig.DEFAULT_ALLOWED_FILE_TYPES,
				DEFAULT_NAME_GENERATOR,
				0);
	}
}
