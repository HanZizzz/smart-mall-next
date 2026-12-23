package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.common.constants.UtilsExMessages;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * @Title: PathUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/2/4 21:28
 * @Description: 文件路径工具类
 * 指定路径不存在则创建（多级目录），存在则直接返回
 */
@Slf4j
public class PathUtil {
	/**
	 * 获取/创建指定路径（核心方法）
	 * @param pathStr 待检查/创建的路径字符串（支持绝对路径/相对路径，如 "D:/data/mall" 或 "./upload/images"）
	 * @return 处理后的 Path 对象（可通过 path.toString() 转为字符串路径）
	 * @throws IllegalArgumentException 路径为空/非法时抛出
	 * @throws IOException 创建路径失败（如权限不足）时抛出
	 */
	public static Path getOrCreatePath(String pathStr) throws IOException {
		// 路径不能为空
		if (pathStr == null || pathStr.trim().isEmpty()) {
			throw new IllegalArgumentException(UtilsExMessages.PATH_STRING_IS_EMPTY);
		}

		// 将字符串转为 Path 对象
		Path targetPath = Paths.get(pathStr.trim());

		// 检查路径是否存在
		if (Files.exists(targetPath)) {
			// 路径存在：直接返回
			return targetPath;
		}

		// 路径不存在：创建多级目录（createDirectories 支持多级，createDirectory 单级）
		try {
			Files.createDirectories(targetPath);
			log.info("路径不存在，已创建：{}", targetPath.toAbsolutePath());
			return targetPath;
		} catch (IOException e) {
			// 捕获创建失败异常（如权限不足、路径非法）
			log.warn("创建路径失败，路径：{}", targetPath.toAbsolutePath());
			throw new IOException(UtilsExMessages.FAILED_TO_CREATE_PATH, e);
		}
	}

	/**
	 * 重载方法：返回字符串类型的路径
	 * @param pathStr 待检查/创建的路径字符串
	 * @return 处理后的绝对路径字符串
	 * @throws IOException 创建/检查路径失败时抛出
	 */
	public static String getOrCreatePathAsString(String pathStr) throws IOException {
		Path path = getOrCreatePath(pathStr);
		// 返回绝对路径字符串，避免相对路径歧义
		return path.toAbsolutePath().toString();
	}

	/**
	 * 获取/创建指定路径（支持多段路径拼接）
	 * @param pathSegments 路径片段（如 "D:", "data", "mall" 或 "upload", "images"）
	 * @return 处理后的 Path 对象
	 * @throws IllegalArgumentException 路径无效时抛出
	 * @throws IOException 创建路径失败时抛出
	 */
	public static Path getOrCreatePath(String... pathSegments) throws IOException {
		if (pathSegments == null || pathSegments.length == 0) {
			throw new IllegalArgumentException(UtilsExMessages.PATH_STRING_IS_EMPTY);
		}

		// 构建路径（自动处理跨平台分隔符）
		Path targetPath = Paths.get(pathSegments[0],
				Arrays.copyOfRange(pathSegments, 1, pathSegments.length));

		if (Files.exists(targetPath)) {
			return targetPath;
		}

		try {
			Files.createDirectories(targetPath);
			log.info("路径不存在，已创建：{}", targetPath.toAbsolutePath());
			return targetPath;
		} catch (IOException e) {
			log.warn("创建路径失败，路径：{}", targetPath.toAbsolutePath());
			throw new IOException(UtilsExMessages.FAILED_TO_CREATE_PATH, e);
		}
	}

	/**
	 * 重载：拼接路径片段并返回绝对路径字符串
	 * @param pathSegments 路径片段
	 * @return 绝对路径字符串
	 * @throws IOException
	 */
	public static String getOrCreatePathAsString(String... pathSegments) throws IOException {
		Path path = getOrCreatePath(pathSegments);
		return path.toAbsolutePath().toString();
	}

	/**
	 * 创建多级目录（基于路径片段），并返回对应的 Web 相对路径（如 /upload/icon）
	 *
	 * @param pathSegments 路径片段，如 {"upload", "icon"}
	 * @return 以 '/' 开头的 Web 路径字符串，如 "/upload/icon"
	 * @throws IllegalArgumentException 当路径片段为空或 null
	 * @throws IOException              创建目录失败时抛出
	 */
	public static String createAndGetWebPath(String... pathSegments) throws IOException {
		if (pathSegments == null || pathSegments.length == 0) {
			throw new IllegalArgumentException(UtilsExMessages.PATH_STRING_IS_EMPTY);
		}

		// 确保物理目录存在
		getOrCreatePath(pathSegments);

		// 构造 Web 路径：直接拼接，与物理路径无关
		return "/" + String.join("/", pathSegments);
	}
}
