package com.ecovira.ecovira.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Controller da página inicial: prepara os dados que a home mostra.
// Por enquanto os dados são fictícios; depois podem vir do banco sem mudar o template.
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pilares", List.of(
                new Pilar("Comprar", "Peças revisadas e com história, por uma fração do preço de uma nova."),
                new Pilar("Trocar", "Seu produto por outro produto. Sem dinheiro, sem burocracia."),
                new Pilar("Doar", "Cede um item em bom estado ao projeto e recebe EcoCoins em troca.")));

        model.addAttribute("passos", List.of(
                new Passo("1", "Escolha o item", "Fotografe, descreva o estado e publique em minutos."),
                new Passo("2", "A equipe revisa", "Conferimos qualidade, higienização e segurança antes de anunciar."),
                new Passo("3", "Alguém encontra", "Compre, troque ou use seus EcoCoins no pagamento."),
                new Passo("4", "O ciclo recomeça", "O produto segue vivo — e você ganha EcoCoins quando doa.")));

        model.addAttribute("etapasEcoCoins", List.of(
                new Etapa("Doe", "Um item em bom estado doado ao projeto vira crédito na sua conta."),
                new Etapa("Acumule", "Seus EcoCoins ficam guardados e podem ser somados a novas doações."),
                new Etapa("Use", "Pague total ou parcialmente um produto da loja com seus créditos.")));

        model.addAttribute("produtosDestaque", List.of(
                new ProdutoDestaque("Bicicleta urbana Caloi 10", "Recife, PE",
                        "Como nova · Revisada pela equipe", "R$ 480,00", 120, "🚲",
                        "Ilustração de uma bicicleta urbana"),
                new ProdutoDestaque("Câmera Canon EOS T3i + lente 18-55mm", "Natal, RN",
                        "Bom estado · Com bateria e alça", "R$ 1.150,00", 280, "📷",
                        "Ilustração de uma câmera fotográfica"),
                new ProdutoDestaque("Cadeira ergonômica ajustável", "João Pessoa, PB",
                        "Como nova · Sem defeitos", "R$ 390,00", 95, "🪑",
                        "Ilustração de uma cadeira de escritório")));

        model.addAttribute("categorias", List.of(
                new Categoria("Casa e decoração"), new Categoria("Eletrônicos"),
                new Categoria("Moda"), new Categoria("Livros"),
                new Categoria("Esporte e lazer")));

        model.addAttribute("metricas", List.of(
                new Metrica("12.480", "Itens reaproveitados"),
                new Metrica("38,6 t", "Resíduos evitados"),
                new Metrica("7,2 t", "CO₂ economizado")));

        model.addAttribute("depoimento", new Depoimento(
                "Vendi a câmera que estava parada há quatro anos e ainda ganhei EcoCoins para comprar livros. Parece pequeno, mas mudou meu jeito de consumir.",
                "Marina Alves", "Recife, PE"));

        return "index";
    }

    // Registros pequenos, usados apenas como dados de exemplo da home.
    public record Pilar(String titulo, String descricao) {
    }

    public record Passo(String numero, String titulo, String descricao) {
    }

    public record Etapa(String titulo, String descricao) {
    }

    public record ProdutoDestaque(String nome, String local, String detalhes, String preco,
            int ecoCoins, String icone, String descricaoImagem) {
    }

    public record Categoria(String nome) {
    }

    public record Metrica(String valor, String rotulo) {
    }

    public record Depoimento(String texto, String autor, String local) {
    }
}
