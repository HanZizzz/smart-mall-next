package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.utils.config.FileUploadConfig;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;

/**
 * @Title: FileUploadUtilTest
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/25 21:12
 * @Description: 文件上传工具测试类
 */
@Slf4j
@SpringBootTest
public class FileUploadUtilTest {

	@Test
	void TestDefaultUploadImage() throws IOException {
		String originalFilename = "test.png";
		String contentType = "image/png";
		byte[] content = new byte[]{1, 2, 3};

		String newName = FileUploadUtil.defaultUploadImage(new MockMultipartFile(
				"file",           // 表单字段名，按需要改
				originalFilename,
				contentType,
				content));
		log.info("上传的文件" + newName);// uploads/b500fe72ed904e67baf6190b1f2fdfba.png
	}
}
