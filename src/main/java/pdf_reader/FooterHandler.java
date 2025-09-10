package pdf_reader;

import com.itextpdf.kernel.events.Event;
import com.itextpdf.kernel.events.IEventHandler;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.kernel.colors.ColorConstants;

public class FooterHandler implements IEventHandler {
    @Override
    public void handleEvent(Event event) {
        PdfDocumentEvent docEvent = (PdfDocumentEvent) event;
        PdfDocument pdfDoc = docEvent.getDocument();
        PdfPage page = docEvent.getPage();
        int pageNumber = pdfDoc.getPageNumber(page);
        Rectangle pageSize = page.getPageSize();
        PdfCanvas pdfCanvas = new PdfCanvas(page.newContentStreamAfter(), page.getResources(), pdfDoc);
        Rectangle rect = new Rectangle(pageSize.getLeft(), pageSize.getBottom(), pageSize.getWidth(), 50); // Footer height
        Canvas canvas = new Canvas(pdfCanvas, rect);

        // Draw a line above footer
        pdfCanvas.setStrokeColor(ColorConstants.LIGHT_GRAY);
        pdfCanvas.setLineWidth(1);
        pdfCanvas.moveTo(pageSize.getLeft() + 30, pageSize.getBottom() + 40);
        pdfCanvas.lineTo(pageSize.getRight() - 30, pageSize.getBottom() + 40);
        pdfCanvas.stroke();

        // Footer text
        Paragraph companyName = new Paragraph("🏢 NextGen Finance Solutions")
                .setFontSize(9)
                .setFontColor(ColorConstants.DARK_GRAY)
                .setFixedLeading(12);
        Paragraph reportTitle = new Paragraph("📄 Mortgage Payment Report")
                .setFontSize(9)
                .setFontColor(ColorConstants.DARK_GRAY)
                .setFixedLeading(12);
        Paragraph pageNum = new Paragraph("Page " + pageNumber)
                .setFontSize(9)
                .setFontColor(ColorConstants.DARK_GRAY)
                .setFixedLeading(12);

        // Align text
        canvas.showTextAligned(companyName, pageSize.getLeft() + 40, pageSize.getBottom() + 25, TextAlignment.LEFT);
        canvas.showTextAligned(reportTitle, pageSize.getWidth() / 2, pageSize.getBottom() + 25, TextAlignment.CENTER);
        canvas.showTextAligned(pageNum, pageSize.getRight() - 40, pageSize.getBottom() + 25, TextAlignment.RIGHT);

        canvas.close();
    }
}
