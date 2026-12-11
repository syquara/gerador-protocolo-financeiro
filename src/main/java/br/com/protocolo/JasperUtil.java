package br.com.protocolo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.apache.pdfbox.multipdf.LayerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.util.Matrix;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Component
public class JasperUtil {

	private static final Logger log = LoggerFactory.getLogger(JasperUtil.class);
	
    public String gerarRelatorio(String path, String jrxmlName, String nomeArquivoPdf, List<ProtocoloDTO> listDTO) {

        try {

        	InputStream jrxml = JasperUtil.class.getResourceAsStream(path.concat(jrxmlName));

            if (jrxml == null) {
            	log.error("Erro gerado: {}", "JRXML não encontrado no classpath: " + path.concat(jrxmlName));
                throw new IllegalArgumentException("JRXML não encontrado no classpath: " + path.concat(jrxmlName));
            }
            
            JasperReport report = JasperCompileManager.compileReport(jrxml);
			JasperPrint print;
			print = JasperFillManager.fillReport(report, null, new JRBeanCollectionDataSource(listDTO, false));
			
			Path pastaPrograma = Paths.get(System.getProperty("user.dir"));
			Path destinoPDF = pastaPrograma.resolve(nomeArquivoPdf);
			
			JasperExportManager.exportReportToPdfFile(print, destinoPDF.toString());
			
			duasPaginasEmUmaVertical(destinoPDF, destinoPDF);
			
            return destinoPDF.toString();

        } catch (Exception e) {
        	log.error("Erro gerado: {}", e);
            throw new RuntimeException("Erro ao gerar ou salvar o PDF", e);
        }
    }
    
    public void duasPaginasEmUmaVertical(Path pdfEntrada, Path pdfSaida) throws IOException {

        try (PDDocument original = PDDocument.load(pdfEntrada.toFile());
             PDDocument novo = new PDDocument()) {

            LayerUtility layerUtility = new LayerUtility(novo);

            int totalPaginas = original.getNumberOfPages();

            for (int i = 0; i < totalPaginas; i += 2) {

                PDPage novaPagina = new PDPage(PDRectangle.A4);
                novo.addPage(novaPagina);

                PDRectangle mediaBox = novaPagina.getMediaBox();
                float largura = mediaBox.getWidth();
                float meiaAltura = mediaBox.getHeight() / 2;

                try (PDPageContentStream content = new PDPageContentStream(novo, novaPagina)) {

                    // ===== PÁGINA DE CIMA =====
                    PDFormXObject cima = layerUtility.importPageAsForm(original, i);

                    float escalaX1 = largura / cima.getBBox().getWidth();
                    float escalaY1 = meiaAltura / cima.getBBox().getHeight();

                    content.saveGraphicsState();
                    content.transform(Matrix.getTranslateInstance(0, meiaAltura));
                    content.transform(Matrix.getScaleInstance(escalaX1, escalaY1));
                    content.drawForm(cima);
                    content.restoreGraphicsState();

                    // ===== PÁGINA DE BAIXO =====
                    if (i + 1 < totalPaginas) {
                        PDFormXObject baixo = layerUtility.importPageAsForm(original, i + 1);

                        float escalaX2 = largura / baixo.getBBox().getWidth();
                        float escalaY2 = meiaAltura / baixo.getBBox().getHeight();

                        content.saveGraphicsState();
                        content.transform(Matrix.getScaleInstance(escalaX2, escalaY2));
                        content.drawForm(baixo);
                        content.restoreGraphicsState();
                    }
                }
            }

            novo.save(pdfSaida.toFile());
        }
    }
}