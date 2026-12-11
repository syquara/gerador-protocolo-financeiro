package br.com.protocolo;

import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ConsoleRunner implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(ConsoleRunner.class);
	
    private final GeracaoService geracaoService;

    public ConsoleRunner(GeracaoService geracaoService) {
        this.geracaoService = geracaoService;
    }

    @Override
    public void run(String... args) throws Exception {

    	log.info("Aplicação iniciada");
    	
        Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .build();

        LineReader reader = LineReaderBuilder.builder()
                .terminal(terminal)
                .build();

        limparConsole(terminal);
        while (true) {
            exibirMenu();

            String opcaoStr = null;
            try {
                opcaoStr = reader.readLine("> ").trim();
            } catch (UserInterruptException | EndOfFileException e) {
            	log.error("Erro gerado: {}", e);
                System.out.println("\nEncerrando...");
                break;
            }

            if (!opcaoStr.matches("\\d+")) {
            	log.info("Opção inválida. Use números.");
                System.out.println("Opção inválida. Use números.");
                continue;
            }

            int opcao = Integer.parseInt(opcaoStr);

            if (opcao == 0) {
            	log.info("Encerrando o programa.");
                System.out.println("Encerrando o programa.");
                break;
            }

            if (opcao == 2) {
            	int ano = solicitarAno(reader);
            	Long numeroProtocolo = solicitarNumeroProtocolo(reader);
            	if(numeroProtocolo > 0 && ano > 0) {
            		geracaoService.gerarParaAno(numeroProtocolo, ano);
            	}
                continue;
            }

            if (opcao == 1) {
            	Long numeroProtocolo = solicitarNumeroProtocolo(reader);
            	int ano = solicitarAno(reader);
                int mes = solicitarMes(reader);
                if(mes > 0 && numeroProtocolo > 0 && ano > 0) {
                	geracaoService.gerarParaMesEspecifico(mes, numeroProtocolo, ano);
                }
                continue;
            }

            log.info("Opção inexistente.");
            System.out.println("Opção inexistente.");
        }
    }

    private void limparConsole(Terminal terminal) {
        terminal.puts(InfoCmp.Capability.clear_screen);
        terminal.flush();
    }
    
    private void exibirMenu() {
    	log.info("Exibindo MENU");
        System.out.println();
        System.out.println("===== MENU =====");
        System.out.println("0 - Sair");
        System.out.println("1 - Gerar para mês específico");
        System.out.println("2 - Gerar para o ano inteiro");
    }

    private int solicitarMes(LineReader reader) {

        String mesStr;
        try {
            mesStr = reader.readLine("Informe o mês (1 a 12): ").trim();
        } catch (UserInterruptException | EndOfFileException e) {
        	log.error("Erro gerado: {}", e);
            System.out.println("\nOperação cancelada.");
            return 0;
        }

        if (!mesStr.matches("\\d+")) {
        	log.info("Mês inválido. Use números.");
            System.out.println("Mês inválido. Use números.");
            return 0;
        }

        int mes = Integer.parseInt(mesStr);

        if (mes < 1 || mes > 12) {
        	log.info("Mês fora do intervalo (1 a 12).");
            System.out.println("Mês fora do intervalo (1 a 12).");
            return 0;
        }

       return mes ;
    }
    
    private int solicitarAno(LineReader reader) {

        String anoStr;
        try {
            anoStr = reader.readLine("Informe o ano: ").trim();
        } catch (UserInterruptException | EndOfFileException e) {
        	log.error("Erro gerado: {}", e);
            System.out.println("\nOperação cancelada.");
            return 0;
        }

        if (!anoStr.matches("\\d+")) {
        	log.info("Ano inválido. Use números.");
            System.out.println("Ano inválido. Use números.");
            return 0;
        }

        int ano = Integer.parseInt(anoStr);
        
        if (ano < 2025) {
        	log.info("Ano fora do intervalo tem que ser maior que 2025.");
            System.out.println("Ano fora do intervalo tem que ser maior que 2025.");
            return 0;
        }

       return ano ;
    }
    
    private Long solicitarNumeroProtocolo(LineReader reader) {

        String numProtocolo;
        try {
        	log.info("Informe o número inicial do protocolo (apenas números): ");
            numProtocolo = reader.readLine("Informe o número inicial do protocolo (apenas números): ").trim();
        } catch (UserInterruptException | EndOfFileException e) {
        	log.error("Erro gerado: {}", e);
            System.out.println("\nOperação cancelada.");
            return 0L;
        }

        if (!numProtocolo.matches("\\d+")) {
        	log.info("Número inválido. Use números.");
            System.out.println("Número inválido. Use números.");
            return 0L;
        }

        Long numero = Long.parseLong(numProtocolo);

        if (numero < 1) {
        	log.info("Numero fora do intervalo (maior que 0).");
            System.out.println("Numero fora do intervalo (maior que 0).");
            return 0L;
        }

       return numero;
    }
}
