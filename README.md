# Gerador de Protocolo Financeiro

Aplicativo de console em Java que gera relatórios PDF com protocolos numerados e uma data para cada dia do mês ou do ano selecionado. O relatório é montado com JasperReports e reorganizado para colocar dois protocolos por página A4.

## Requisitos

- Java 17 ou superior.
- Maven 3.6 ou superior para compilar pelo comando `mvn` (opcional: o projeto inclui Maven Wrapper).

## Executar

Na raiz do projeto, use o Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

Ou compile o JAR executável e inicie-o:

```powershell
.\mvnw.cmd clean package
java -jar target\gerador-protocolo-financeiro-0.0.1-SNAPSHOT.jar
```

No Windows, também é possível executar `executar_gerador.bat` quando o JAR esperado pelo script estiver disponível. O arquivo `leia-me.txt.txt` menciona `gerador-protocolo-financeiro.jar`; o nome do JAR produzido por padrão pelo Maven está em `target` e inclui a versão, conforme o comando acima.

## Usar o menu

Ao iniciar, o programa apresenta estas opções:

```text
0 - Sair
1 - Gerar para mês específico
2 - Gerar para o ano inteiro
```

Informe os valores solicitados no console:

- **Mês específico:** número do protocolo inicial, ano e mês de 1 a 12.
- **Ano inteiro:** ano e número do protocolo inicial.

O número do protocolo inicial deve ser positivo. O programa aceita anos a partir de 2025.

Os PDFs são salvos no diretório de trabalho atual, isto é, na pasta de onde o aplicativo foi iniciado. Os nomes seguem os formatos `Relatorio_Mensal_<mês>_<ano>.pdf` e `Relatorio_Anual_<ano>.pdf`.

## Estrutura do projeto

```text
src/main/java/br/com/protocolo/
├── GeradorProtocoloFinanceiroApplication.java  # Inicialização Spring Boot
├── ConsoleRunner.java                           # Menu e entrada de dados
├── GeracaoService.java                          # Datas e números dos protocolos
├── JasperUtil.java                              # Geração e composição do PDF
└── ProtocoloDTO.java                            # Dados de cada protocolo

src/main/resources/
├── application.properties
├── logback-spring.xml
└── reports/protocolo.jrxml                      # Modelo do relatório
```

## Tecnologias

- Java 17 e Spring Boot 4.
- Maven e Maven Wrapper.
- JasperReports para preencher o modelo JRXML e exportar PDFs.
- Apache PDFBox para compor duas páginas do relatório em uma página A4.
- JLine para interação no console.

## Testes

Execute os testes automatizados com:

```powershell
.\mvnw.cmd test
```

