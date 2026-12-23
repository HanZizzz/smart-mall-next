package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @Title: UtilsExMessages
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.enums
 * @Date: 2026/1/24 23:22
 * @Description: 全局异常枚举类
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE) // 构造器私有
public class UtilsExMessages {
	/**
	 * 工具类异常
	 */
	// 密码加密工具
	public static final String PENDING_VERIFICATION_PASSWORD_IS_EMPTY = "待验证的原始密码不能为空，且不能仅包含空白字符！";
	public static final String ORIGINAL_PASSWORD_IS_EMPTY = "原始密码不能为空，且不能仅包含空白字符！";
	public static final String ENCODED_PASSWORD_IS_EMPTY = "加密后的密码不能为空，且不能仅包含空白字符！";

	// JWT工具类
	public static final String JWT_INITIALIZATION_FAILED = "JWT初始化失败，请检查PEM文件路径和格式！";

	// 加密工具类
	public static final String AES_256_CBC_ENCRYPTION_FAILED = "AES-256-CBC加密失败！";
	public static final String AES_256_CBC_DECRYPTION_FAILED = "AES-256-CBC解密失败！";
	public static final String AES_256_CBC_INVALID_KEY = "AES密钥无效，需为32字节的字符串！";
	public static final String CIPHERTEXT_FORMAT_ERROR = "密文格式错误！";
	public static final String CIPHERTEXT_LENGTH_IS_INSUFFICIENT = "密文格式错误，长度不足！";
	public static final String PENDING_ENCRYPTION_PLAINTEXT_IS_EMPTY = "待加密的明文不能为空！";
	public static final String PENDING_DECRYPTION_CIPHERTEXT_IS_EMPTY = "待解密的密文不能为空！";

	// 文件上传工具类
	public static final String UNSUPPORTED_FILE_TYPE = "不支持的文件类型！";
	public static final String UNSUPPORTED_REMOTE_FILE_TYPE = "不支持的远程文件类型！";
	public static final String REMOTE_FILE_DOWNLOAD_FAILED = "远程文件下载失败！";
	public static final String FAILED_TO_SAVE_THE_FILE = "文件保存失败！";
	public static final String FILE_URL_CANNOT_BE_EMPTY = "文件URL不能为空！";
	public static final String UPLOAD_FILE_IS_EMPTY = "上传的文件为空！";
	public static final String UPLOAD_DIRECTORY_CANNOT_BE_EMPTY = "上传目录不能为空！";
	public static final String FILE_SIZE_EXCEEDS_LIMIT = "文件大小超出限制！最大允许：{0}MB，当前文件：{1}MB";
	public static final String REMOTE_FILE_SIZE_EXCEEDS_LIMIT = "远程文件大小超出限制！最大允许：{0}MB，当前文件：{1}MB";


	// 文件路径工具类
	public static final String PATH_STRING_IS_EMPTY = "路径字符串不能为空！";
	public static final String FAILED_TO_CREATE_PATH = "创建路径失败！";
	public static final String PATH_PARAMS_IS_EMPTY = "路径参数不能为空！";
	public static final String FILE_NOT_FOUND = "文件不在上传根目录！";
	public static final String FILE_PATH_CANNOT_BE_EMPTY = "文件路径不能为空！";
	public static final String PATH_IS_NOT_A_FILE = "路径不能是一个文件！";
	public static final String FAILED_TO_DELETE_THE_FILE = "删除文件失败！";
	public static final String FILE_PATH_LIST_IS_EMPTY = "文件路径列表不能为空！";


}
