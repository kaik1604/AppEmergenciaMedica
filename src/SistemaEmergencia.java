package emergencia;

import java.util.Scanner;

public class SistemaEmergencia {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Cadastro de Ficha Médica de Emergência ===");
        System.out.print("Nome completo: ");
        String nome = scanner.nextLine();

        System.out.print("Tipo sanguíneo (ex: O+, A-, etc): ");
        String tipoSanguineo = scanner.nextLine();

        System.out.print("Observações gerais: ");
        String observacoes = scanner.nextLine();

        emergencia.PessoaEmergencia pessoa = new emergencia.PessoaEmergencia(nome, tipoSanguineo, observacoes);

        System.out.print("Deseja adicionar alergias? (s/n): ");
        if (scanner.nextLine().equalsIgnoreCase("s")) {
            while (true) {
                System.out.print("Digite uma alergia (ou 'fim' para parar): ");
                String alergia = scanner.nextLine();
                if (alergia.equalsIgnoreCase("fim")) break;
                pessoa.adicionarAlergia(alergia);
            }
        }

        System.out.print("Deseja adicionar doenças crônicas? (s/n): ");
        if (scanner.nextLine().equalsIgnoreCase("s")) {
            while (true) {
                System.out.print("Digite uma doença (ou 'fim' para parar): ");
                String doenca = scanner.nextLine();
                if (doenca.equalsIgnoreCase("fim")) break;
                pessoa.adicionarDoenca(doenca);
            }
        }

        System.out.print("Deseja adicionar medicamentos? (s/n): ");
        if (scanner.nextLine().equalsIgnoreCase("s")) {
            while (true) {
                System.out.print("Digite um medicamento (ou 'fim' para parar): ");
                String medicamento = scanner.nextLine();
                if (medicamento.equalsIgnoreCase("fim")) break;
                pessoa.adicionarMedicamento(medicamento);
            }
        }

        System.out.print("Deseja adicionar contatos de emergência? (s/n): ");
        if (scanner.nextLine().equalsIgnoreCase("s")) {
            while (true) {
                System.out.print("Nome do contato: ");
                String nomeContato = scanner.nextLine();

                System.out.print("Telefone do contato: ");
                String telefone = scanner.nextLine();

                pessoa.adicionarContato(new ContatoEmergencia(nomeContato, telefone));

                System.out.print("Adicionar outro? (s/n): ");
                if (!scanner.nextLine().equalsIgnoreCase("s")) break;
            }
        }

        System.out.println("\n=== Ficha médica gerada com sucesso ===\n");
        System.out.println(pessoa.getFichaCompleta());

        scanner.close();
    }
}
