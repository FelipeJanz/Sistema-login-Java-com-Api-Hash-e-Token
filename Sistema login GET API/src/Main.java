import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import java.util.HashMap;
import java.security.MessageDigest;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Main {

    // Função de hash
    public static String hashSenha(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(senha.getBytes());

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Função de criação do Token de recuperação
    public static String gerarToken() {
        return UUID.randomUUID().toString().substring(0, 6);
    }

    public static void main(String[] args) throws Exception {

        int tentativas = 0;
        Scanner sc = new Scanner(System.in);
        HashMap<String, String> db = new HashMap<>();

        //Get da API
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://jsonplaceholder.typicode.com/users"))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        String json = response.body();

        // converter texto JSON para objeto que o Java entende
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);

        for (JsonNode user : root) {
            String email = user.get("email").asText();
            String zipcode = user.get("address").get("zipcode").asText();

            db.put(email, hashSenha(zipcode));
        }

        boolean loginSucesso = false;

        // Loop principal
        while (true) {

            System.out.print("\nDigite seu email: ");
            String usuarioLogin = sc.nextLine();

            System.out.print("Digite a senha: ");
            String senhaLogin = sc.nextLine();

            // Login realizado corretamente
            if (db.containsKey(usuarioLogin) &&
                    db.get(usuarioLogin).equals(hashSenha(senhaLogin))) {

                System.out.println("Login realizado com sucesso!");
                break;
            }

            // Erro de login e começar as tentativas
            System.out.println("Email ou senha incorretos!");
            System.out.println("Tentativas restantes: " + (4 - tentativas));
            tentativas++;

            // Bloqueio da conta, email de recuperação e uso do Token
            if (tentativas == 5) {
                System.out.println("\nConta bloqueada!");

                while (true) {
                    System.out.print("Digite seu email para recuperação: ");
                    emailRecuperacao = sc.nextLine();

                    if (db.containsKey(emailRecuperacao)) {
                        break; //email valido sai do loop
                    } else {
                        System.out.println("Email não encontrado! Tente novamente.");
                    }
                }


                // Faz a comparação do Token criado com o Token recebido
                String token = gerarToken();
                System.out.println("Token de recuperação (simulação): " + token);

                System.out.print("Digite o token: ");
                String tokenDigitado = sc.nextLine();

                if (token.equals(tokenDigitado)) {

                    System.out.print("Digite a nova senha: ");
                    String novaSenha = sc.nextLine();

                    db.put(emailRecuperacao, hashSenha(novaSenha));

                    System.out.println("Senha redefinida com sucesso!");
                    System.out.println("Faça login novamente.");

                } else {
                    System.out.println("Token inválido!");
                }

                // Após a senha ter sido redefinida, volta ao loop principal
                tentativas = 0;
                continue;
            }
        }
        sc.close();
    }
}