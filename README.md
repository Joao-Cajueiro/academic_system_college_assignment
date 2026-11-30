# EduConnect

Sistema acadêmico em Java, executado pelo terminal, para gerenciamento de cursos, turmas, usuários, provas e notas.

## Pré-requisitos

- Java JDK 17 ou superior

## Executar

Na pasta do projeto, compile e execute:

```powershell
javac -d out *.java dto/*.java model/*.java repository/*.java service/*.java ui/*.java
java -cp out Main
```

## Credenciais de demonstração

Ao iniciar o sistema, selecione **Entrar** e informe uma das seguintes contas:

### Alunos

| Nome | Identificação | Senha |
|---|---|---|
| João Victor | `joaovictorcajueiro` | `student1` |
| Albert Einstein | `student2` | `student2` |

### Professores

| Nome | Identificação | Senha |
|---|---|---|
| Alan Turing | `alan_turing` | `teacher1` |
| Grace Hopper | `grace_hopper` | `teacher2` |

### Administrador

| Nome | Identificação | Senha |
|---|---|---|
| Admin | `admin` | `admin1` |
