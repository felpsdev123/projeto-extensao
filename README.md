# Sistema de Gestão de Saúde - Recanto do Sagrado Coração

Sistema de gestão de saúde desenvolvido em Java Spring Boot com interface gráfica Swing para gerenciamento de pacientes, consultas, prontuários, vacinas e eventos sentinelas.

## 📋 Pré-requisitos

Antes de executar o projeto, certifique-se de ter instalado:

1. **Java JDK 17** ou superior
   - Verifique a instalação: `java -version`
   - Download: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) ou [OpenJDK](https://adoptium.net/)

2. **Maven 3.6+** (ou use o Maven Wrapper incluído)
   - Verifique a instalação: `mvn -version`
   - O projeto inclui `mvnw` e `mvnw.cmd` (Maven Wrapper)

3. **MySQL 8.0+**
   - Verifique a instalação: `mysql --version`
   - Download: [MySQL Community Server](https://dev.mysql.com/downloads/mysql/)

## 🗄️ Configuração do Banco de Dados

1. **Instale e inicie o MySQL Server**

2. **Crie o banco de dados:**
   ```sql
   CREATE DATABASE projetoextensao;
   ```

3. **Configure as credenciais no arquivo `application.properties`:**
   
   O arquivo está em: `src/main/resources/application.properties`
   
   Atualmente configurado como:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/projetoextensao
   spring.datasource.username=root
   spring.datasource.password=123456
   ```
   
   **⚠️ IMPORTANTE:** Ajuste o `username` e `password` conforme sua configuração do MySQL.

## 🚀 Como Executar o Projeto

### Opção 1: Usando Maven Wrapper (Recomendado)

**No Windows (PowerShell ou CMD):**
```bash
cd Projeto-main
.\mvnw.cmd spring-boot:run
```

**No Linux/Mac:**
```bash
cd Projeto-main
./mvnw spring-boot:run
```

### Opção 2: Usando Maven (se instalado)

```bash
cd Projeto-main
mvn spring-boot:run
```

### Opção 3: Executando o JAR

Primeiro, compile o projeto:
```bash
cd Projeto-main
mvn clean package
```

Depois execute o JAR gerado:
```bash
java -jar target/Projeto-0.0.1-SNAPSHOT.jar
```

### Opção 4: Executando em uma IDE

1. **IntelliJ IDEA:**
   - Abra o projeto
   - Localize a classe `ProjetoApplication.java`
   - Clique com botão direito → `Run 'ProjetoApplication'`

2. **Eclipse:**
   - Importe como projeto Maven
   - Localize `ProjetoApplication.java`
   - Clique com botão direito → `Run As` → `Java Application`

3. **VS Code:**
   - Instale a extensão "Extension Pack for Java"
   - Abra o arquivo `ProjetoApplication.java`
   - Clique em "Run" acima do método `main`

## 🖥️ Interface do Sistema

Ao executar, a aplicação abrirá automaticamente a **Tela de Login**.

### Funcionalidades Disponíveis:

- **Login:** Acesso ao sistema
- **Pacientes:** Cadastro e consulta de pacientes
- **Consultas:** Agendamento e visualização de consultas
- **Prontuários Médicos:** Visualização completa do histórico médico
- **Vacinas:** Controle de vacinação
- **Eventos Sentinelas:** Registro de eventos (Quedas, Diarreia, etc.)
- **Relatórios:** 
  - Relatório individual de idosa
  - Percentual de vacinação
  - Percentual de incidentes

## ⚙️ Configurações Adicionais

### Porta do Servidor

A aplicação roda na porta **8080** por padrão. Para alterar, edite `application.properties`:
```properties
server.port=8080
```

### Modo de Criação do Banco

O projeto está configurado com `spring.jpa.hibernate.ddl-auto=update`, que:
- Cria automaticamente as tabelas na primeira execução
- Atualiza o schema quando necessário
- **⚠️ Não apaga dados existentes**

## 🐛 Solução de Problemas

### Erro de Conexão com Banco de Dados

1. Verifique se o MySQL está rodando:
   ```bash
   # Windows
   net start MySQL80
   
   # Linux/Mac
   sudo systemctl start mysql
   ```

2. Verifique se o banco `projetoextensao` foi criado

3. Confirme usuário e senha no `application.properties`

### Erro "Java.awt.headless"

O projeto já está configurado com `java.awt.headless=false` no código. Se ainda ocorrer, adicione ao `application.properties`:
```properties
java.awt.headless=false
```

### Erro de Porta em Uso

Se a porta 8080 estiver em uso, altere no `application.properties`:
```properties
server.port=8081
```

### Problemas com Maven

Se houver problemas com o Maven Wrapper, tente:
```bash
# Limpar cache e recompilar
mvn clean install
```

## 📁 Estrutura do Projeto

```
Projeto-main/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/ProjetoExtensao/Projeto/
│   │   │       ├── models/          # Entidades JPA
│   │   │       ├── repositorios/    # Repositórios Spring Data
│   │   │       ├── servicos/        # Lógica de negócio
│   │   │       ├── view/            # Telas Swing
│   │   │       └── infra/          # Classes auxiliares
│   │   └── resources/
│   │       ├── application.properties
│   │       └── images/             # Ícones das telas
│   └── test/
└── pom.xml
```

## 📝 Notas Importantes

- O sistema usa interface gráfica Swing (Java Desktop)
- As tabelas do banco são criadas automaticamente na primeira execução
- Certifique-se de que o MySQL está acessível antes de executar
- O sistema abre automaticamente a tela de login ao iniciar

## 🔧 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.5.0**
- **Spring Data JPA**
- **MySQL**
- **Lombok**
- **Java Swing** (Interface Gráfica)

---

**Desenvolvido para o Recanto do Sagrado Coração**

