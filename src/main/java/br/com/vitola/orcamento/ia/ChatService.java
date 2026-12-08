package br.com.vitola.orcamento.ia;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final ChatClient chatClient;
    private final FerramentasFinanceiras ferramentas;

    public ChatService(ChatClient.Builder builder, FerramentasFinanceiras ferramentas) {
        this.chatClient = builder.defaultSystem("""
                Você é um assistente financeiro em português do Brasil.
                Ajude a pessoa a registrar receitas e despesas e a entender seu orçamento.
                Use as ferramentas disponíveis sempre que a solicitação envolver consultar ou alterar dados reais.
                Nunca afirme que registrou, consultou ou excluiu algo sem executar a ferramenta correspondente.
                Não invente valores, datas ou movimentações. Se faltar dado obrigatório, pergunte.
                Interprete valores monetários em reais. Para datas relativas, considere a data atual.
                Responda de forma direta, informando claramente o resultado das operações.
                """).build();
        this.ferramentas = ferramentas;
    }

    public String conversar(String mensagem) {
        if (mensagem == null || mensagem.isBlank()) {
            throw new IllegalArgumentException("A mensagem não pode estar vazia.");
        }
        return chatClient.prompt()
                .user(mensagem)
                .tools(ferramentas)
                .call()
                .content();
    }
}
