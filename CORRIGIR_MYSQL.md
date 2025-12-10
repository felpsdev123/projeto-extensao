# 🔧 Como Corrigir o Erro de Conexão MySQL

## ❌ Erro Atual:
```
Access denied for user 'root'@'localhost' (using password: YES)
```

## ✅ Soluções:

### Opção 1: Corrigir a Senha no application.properties

1. Abra o arquivo: `src/main/resources/application.properties`

2. Altere a linha da senha para a senha correta do seu MySQL:
   ```properties
   spring.datasource.password=SUA_SENHA_AQUI
   ```

3. Salve o arquivo

### Opção 2: Criar o Banco de Dados

Execute no MySQL (MySQL Workbench, phpMyAdmin ou linha de comando):

```sql
CREATE DATABASE IF NOT EXISTS projetoextensao;
```

### Opção 3: Verificar se o MySQL está rodando

**Windows:**
```powershell
# Verificar se está rodando
Get-Service -Name MySQL*

# Se não estiver rodando, iniciar:
net start MySQL80
# ou
net start MySQL
```

**Ou pelo Gerenciador de Serviços:**
- Pressione `Win + R`
- Digite `services.msc`
- Procure por "MySQL" e inicie o serviço

## 📝 Passos Rápidos:

1. **Verifique a senha do MySQL:**
   - Abra o MySQL Workbench ou linha de comando
   - Tente fazer login com: usuário `root` e senha `123456`
   - Se não funcionar, use sua senha real

2. **Atualize o application.properties:**
   - Se a senha for diferente de `123456`, altere no arquivo

3. **Crie o banco de dados:**
   ```sql
   CREATE DATABASE projetoextensao;
   ```

4. **Execute a aplicação novamente:**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

