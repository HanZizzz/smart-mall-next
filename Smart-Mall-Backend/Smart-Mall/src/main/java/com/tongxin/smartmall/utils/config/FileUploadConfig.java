package com.tongxin.smartmall.utils.config;


import java.util.Set;

/**
 * @Title: FileUploadConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils.config
 * @Date: 2026/1/25 17:00
 * @Description: 文件上传配置类
 */
public class FileUploadConfig {

	// 默认允许的图片类型（可扩展）
	// 其中svg可能包含恶意脚本，需校验，待实现
	public static final Set<String> DEFAULT_ALLOWED_IMAGE_TYPES = Set.of(
			"image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp", "image/svg+xml"
	);

	// 默认允许的通用文件类型（如文档）
	public static final Set<String> DEFAULT_ALLOWED_FILE_TYPES = Set.of(
			"image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp", "image/svg+xml",
			"application/pdf",
			"text/plain",
			"application/msword",
			"application/vnd.openxmlformats-officedocument.wordprocessingml.document", // .docx
			"application/vnd.ms-excel",
			"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" // .xlsx
	);

	// ========== 文件大小相关配置 ==========
	// 单位转换常量
	public static final long BYTES_PER_KB = 1024;
	public static final long BYTES_PER_MB = BYTES_PER_KB * 1024;
	public static final long BYTES_PER_GB = BYTES_PER_MB * 1024;

	// 默认单文件最大大小（5MB）
	public static final long DEFAULT_MAX_FILE_SIZE = 5 * BYTES_PER_MB;
	// 默认图片文件最大大小（5MB）
	public static final long DEFAULT_MAX_IMAGE_SIZE = 5 * BYTES_PER_MB;


	// buffer缓冲区大小
	public static final int BUFFER_SIZE = 8192;

	// 下载连接超时
	public static final int CONNECT_TIMEOUT = 5000;

	// 读文件超时
	public static final int READ_TIMEOUT = 10000;

	// Content-Disposition
	public static final String FILE_HEADER_FIELD = "Content-Disposition";

	// 文件头字段
	public static final String FILENAME_HEAD = "filename=";

	// 下载方法
	public static final String DOWNLOAD_METHOD = "GET";

	// 下载文件信息
	public static final String DOWNLOADED_FILE = "downloaded_file";

}
