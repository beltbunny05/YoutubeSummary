package br.com.youtuberesumo;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Cole o link do YouTube: ");
            if (!scanner.hasNextLine()) {
                return;
            }

            String id = extrairId(scanner.nextLine().trim());
            String url = "https://www.youtube.com/watch?v=" + id;

            String markdown = """
                    # Resumo do vídeo

                    [Abrir vídeo no YouTube](%s)

                    ## Resumo

                    _Aguardando integração com a IA._

                    ## Pontos principais
                    """.formatted(url);

            Path pasta = Files.createDirectories(Path.of("resumos"));
            Path arquivo = pasta.resolve(id + ".md");
            Files.writeString(arquivo, markdown);

            System.out.println("Arquivo salvo em: " + arquivo.toAbsolutePath());
        } catch (IllegalArgumentException e) {
            System.err.println("Cole um link HTTPS de vídeo do YouTube.");
        } catch (IOException e) {
            System.err.println("Erro ao salvar o Markdown: " + e.getMessage());
        }
    }

    private static String extrairId(String link) {
        URI uri = URI.create(link);

        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
            throw new IllegalArgumentException("Link inválido");
        }

        String host = uri.getHost().toLowerCase(Locale.ROOT);
        String caminho = uri.getPath();

        String id = switch (host) {
            case "youtu.be" -> caminho.replaceFirst("^/", "");
            case "youtube.com", "www.youtube.com", "m.youtube.com" -> {
                if (caminho.startsWith("/shorts/")) {
                    yield caminho.substring("/shorts/".length());
                }
                if (caminho.equals("/watch")) {
                    yield lerParametroVideo(uri.getRawQuery());
                }
                yield "";
            }
            default -> "";
        };

        if (!id.matches("[A-Za-z0-9_-]{11}")) {
            throw new IllegalArgumentException("ID de vídeo inválido");
        }
        return id;
    }

    private static String lerParametroVideo(String consulta) {
        if (consulta == null) {
            return "";
        }

        for (String parametro : consulta.split("&")) {
            if (parametro.startsWith("v=")) {
                return parametro.substring(2);
            }
        }
        return "";
    }
}