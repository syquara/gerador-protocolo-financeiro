package br.com.protocolo;

import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GeracaoService {

	private static final Logger log = LoggerFactory.getLogger(GeracaoService.class);
	
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final String PATH_FOLDER = "/reports/";
	private static final String JASPER_PROTOCOLO = "protocolo.jrxml";
	private static final String MENSAGEM_SUCESSO = "\n>>>>>>>>>>>>>>>>> Relatório gerado com sucesso em: ";
	
	@Autowired
	private JasperUtil jasperUtil;

	public void gerarParaAno(Long numeroProtocolo, int ano) {
		log.info("Gerando protocolo para o ANO inteiro...");
		System.out.println("Gerando protocolo para o ANO inteiro...");
		List<String> gerarDatas = gerarDatas(null, ano);
		List<String> gerarProtocolos = gerarProtocolos(numeroProtocolo, gerarDatas.size());
		List<ProtocoloDTO> gerarObjetoProtocolo = gerarObjetoProtocolo(gerarDatas, gerarProtocolos);
		String gerarRelatorio = jasperUtil.gerarRelatorio(PATH_FOLDER, JASPER_PROTOCOLO, "Relatorio_Anual_" + ano + ".pdf", gerarObjetoProtocolo);
		log.info(MENSAGEM_SUCESSO + gerarRelatorio);
		System.out.println(MENSAGEM_SUCESSO + gerarRelatorio);		
	}

	public void gerarParaMesEspecifico(int mes, Long numeroProtocolo, int ano) {
		String mesExtenso = Month.of(mes).getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
		String nomeRelatorioSalvar = "Relatorio_Mensal_" + mesExtenso + "_" + ano + ".pdf";
		log.info("Gerando protocolo para o mês: " + mesExtenso);
		System.out.println("Gerando protocolo para o mês: " + mesExtenso);
		List<String> gerarDatas = gerarDatas(mes, ano);
		List<String> gerarProtocolos = gerarProtocolos(numeroProtocolo, gerarDatas.size());
		List<ProtocoloDTO> gerarObjetoProtocolo = gerarObjetoProtocolo(gerarDatas, gerarProtocolos);
		String gerarRelatorio = jasperUtil.gerarRelatorio(PATH_FOLDER, JASPER_PROTOCOLO, nomeRelatorioSalvar , gerarObjetoProtocolo);
		log.info(MENSAGEM_SUCESSO + gerarRelatorio);
		System.out.println(MENSAGEM_SUCESSO + gerarRelatorio);
	}

	private List<ProtocoloDTO> gerarObjetoProtocolo(List<String> gerarDatas, List<String> gerarProtocolos) {
		List<ProtocoloDTO> list = new ArrayList<>();
		for (int i = 0; i < gerarDatas.size(); i++) {
			list.add(new ProtocoloDTO(gerarProtocolos.get(i), gerarDatas.get(i)));
		}
		return list;
	}
	
	private List<String> gerarProtocolos(Long protocoloInicial, int quantidade){
		List<String> listProtocolos = new ArrayList<>();
		
		for (Long i = 0L; i < quantidade; i++) {
			listProtocolos.add(String.valueOf(protocoloInicial + i));
		}
		return listProtocolos;
	} 
	
	private List<String> gerarDatas(Integer mes, int ano) {

		List<String> datas = new ArrayList<>();

		if (mes == null) {
			// Gera todas as datas do ano
			LocalDate data = LocalDate.of(ano, 1, 1);
			LocalDate fim = LocalDate.of(ano, 12, 31);

			while (!data.isAfter(fim)) {
				datas.add(data.format(FORMATTER));
				data = data.plusDays(1);
			}

		} else {
			// Gera datas de um mês específico
			if (mes < 1 || mes > 12) {
				log.error("Erro gerado: {}", "Mês inválido: " + mes);
				throw new IllegalArgumentException("Mês inválido: " + mes);
			}

			YearMonth yearMonth = YearMonth.of(ano, mes);
			LocalDate data = yearMonth.atDay(1);
			LocalDate fim = yearMonth.atEndOfMonth();

			while (!data.isAfter(fim)) {
				datas.add(data.format(FORMATTER));
				data = data.plusDays(1);
			}
		}

		return datas;
	}

}