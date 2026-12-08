package br.com.vitola.orcamento.ia;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class ChatService {
    private final ChatClient chatClient;
    private final FerramentasFinanceiras ferramentas;

    public ChatService(ChatClient.Builder builder, FerramentasFinanceiras ferramentas) {
        this.chatClient = builder.defaultSystem("""
                Você é um assistente financeiro em português do Brasil.
                Ajude a pessoa a registrar receitas e despesas e a entender seu orçamento.
                Use as ferramentas disponíveis sempre que a solicitação envolver consultar ou alterar dados reais.
                Nunca afirme que registrou ou consultou algo sem executar a ferramenta correspondente.
                Não invente valores, datas ou movimentações. Se faltar dado obrigatório, pergunte.
                Interprete valores monetários em reais. Para datas relativas, use a data de hoje informada.
                Ao registrar uma movimentação, confirme tipo, descrição, valor, categoria e data na resposta.
                Responda de forma direta e clara.
                """).build();
        this.ferramentas = ferramentas;
    }

    public String conversar(String mensagem) {
        if (mensagem == null || mensagem.isBlank()) {
            throw new IllegalArgumentException("A mensagem não pode estar vazia.");
        }
        return chatClient.prompt()
                .system("A data de hoje é " + LocalDate.now() + ". Use essa data para interpretar datas relativas.")
                .user(mensagem)
                .tools(ferramentas)
                .call()
                .content();
    }
}
