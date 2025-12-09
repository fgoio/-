package com.yupi.yuaiagent.tools.tool;

import cn.hutool.core.io.FileUtil;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.yupi.yuaiagent.constant.FileConstant;
import com.yupi.yuaiagent.tools.model.ToolCategory;
import com.yupi.yuaiagent.tools.model.ToolResult;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;

/**
 * PDF 生成工具
 */
public class PDFGenerationTool implements AITool {

    @Override
    public String getToolName() {
        return "PDFGenerationTool";
    }

    @Override
    public String getToolDescription() {
        return "生成 PDF 文件的工具";
    }

    @Override
    public ToolCategory getToolCategory() {
        return ToolCategory.DOCUMENT;
    }

    @Tool(description = "Generate a PDF file with given content", returnDirect = false)
    public ToolResult generatePDF(
            @ToolParam(description = "Name of the file to save the generated PDF") String fileName,
            @ToolParam(description = "Content to be included in the PDF") String content) {
        long startTime = System.currentTimeMillis();
        String fileDir = FileConstant.FILE_SAVE_DIR + "/pdf";
        String filePath = fileDir + "/" + fileName;
        try {
            // 创建目录
            FileUtil.mkdir(fileDir);
            // 创建 PdfWriter 和 PdfDocument 对象
            try (PdfWriter writer = new PdfWriter(filePath);
                    PdfDocument pdf = new PdfDocument(writer);
                    Document document = new Document(pdf)) {
                // 自定义字体（需要人工下载字体文件到特定目录）
                // String fontPath = Paths.get("src/main/resources/static/fonts/simsun.ttf")
                // .toAbsolutePath().toString();
                // PdfFont font = PdfFontFactory.createFont(fontPath,
                // PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
                // 使用内置中文字体
                PdfFont font = PdfFontFactory.createFont("STSongStd-Light", "UniGB-UCS2-H");
                document.setFont(font);
                // 创建段落
                Paragraph paragraph = new Paragraph(content);
                // 添加段落并关闭文档
                document.add(paragraph);
            }
            long endTime = System.currentTimeMillis();
            return ToolResult.success("PDF generated successfully to: " + filePath, endTime - startTime, getToolName());
        } catch (IOException e) {
            long endTime = System.currentTimeMillis();
            return ToolResult.error("Error generating PDF: " + e.getMessage(), endTime - startTime, getToolName());
        }
    }
}
