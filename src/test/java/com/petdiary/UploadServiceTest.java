package com.petdiary;

import com.petdiary.exception.BizException;
import com.petdiary.service.impl.UploadServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UploadServiceTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("真实 PNG 文件头可以上传")
    void acceptRealPngHeader() {
        UploadServiceImpl service = service();
        byte[] png = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0};
        MockMultipartFile file = new MockMultipartFile(
                "file", "pet.png", "image/png", png);

        String path = service.saveImage(file);
        assertTrue(path.startsWith("uploads/"));
        assertTrue(path.endsWith(".png"));
    }

    @Test
    @DisplayName("文本改名为 png 会被文件头校验拒绝")
    void rejectFakePng() {
        UploadServiceImpl service = service();
        MockMultipartFile file = new MockMultipartFile(
                "file", "fake.png", "image/png", "not an image".getBytes());

        assertThrows(BizException.class, () -> service.saveImage(file));
    }

    @Test
    @DisplayName("扩展名与真实内容不一致会被拒绝")
    void rejectMismatchedExtension() {
        UploadServiceImpl service = service();
        byte[] jpg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0, 0};
        MockMultipartFile file = new MockMultipartFile(
                "file", "pet.png", "image/png", jpg);

        assertThrows(BizException.class, () -> service.saveImage(file));
    }

    private UploadServiceImpl service() {
        UploadServiceImpl service = new UploadServiceImpl();
        ReflectionTestUtils.setField(service, "uploadDir", tempDir.toString());
        return service;
    }
}
