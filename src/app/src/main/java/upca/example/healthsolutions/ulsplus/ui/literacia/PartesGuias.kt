package upca.example.healthsolutions.ulsplus.ui.literacia

data class ParteGuia(
    val titulo : String,
    val frases : List<String>
)

const val AVISO_RESUMO = "Resumo escrito pela equipa da ULS+. A ULSBE ainda não o reviu. " +
    "Não substitui o seu médico, enfermeiro ou farmacêutico."

// ROADMAP M3.2: texto de cada capítulo para ler ou ouvir na app, escrito a partir dos PDF da ULSBE.
val partesDosGuias : Map<String, List<ParteGuia>> = mapOf(
    "gravidez" to listOf(
        ParteGuia("Consultas", listOf(
            "Se quer engravidar, peça uma consulta antes da gravidez.",
            "A primeira consulta de gravidez deve ser antes das 12 semanas.",
            "Pode levar consigo uma pessoa da sua confiança."
        )),
        ParteGuia("Vacinas e suplementos", listOf(
            "A vacina da tosse convulsa é recomendada em cada gravidez, entre as 20 e as 36 semanas. Pergunte também pela da gripe.",
            "O ácido fólico, o iodo e o ferro são importantes para o bebé. Fale com a sua equipa de saúde sobre os suplementos.",
            "Se tem uma doença da tiroide, avise: o suplemento de iodo não é indicado para si."
        )),
        ParteGuia("Cuidados a ter", listOf(
            "Qualquer perda de sangue durante a gravidez deve ser avaliada.",
            "Evite o tabaco, o álcool e as drogas. Fazem mal ao bebé.",
            "Não tome nada para dormir por sua conta."
        )),
        ParteGuia("Como se sente", listOf(
            "A depressão pode aparecer na gravidez e depois do parto.",
            "Tristeza, cansaço, falta de interesse, sentir-se inútil ou ter pensamentos de morte são sinais para pedir ajuda.",
            "Não fique com isto só para si. Fale com a sua equipa de saúde."
        )),
        ParteGuia("Depois do parto", listOf(
            "Vá à consulta das primeiras quatro a seis semanas.",
            "Até aos seis meses, o leite materno chega para alimentar o bebé.",
            "Se tiver dificuldade em amamentar, peça apoio a um profissional de saúde."
        ))
    ),
    "vacinacao" to listOf(
        ParteGuia("Para que servem", listOf(
            "As vacinas protegem contra doenças graves.",
            "Quando muitas pessoas estão vacinadas, a doença passa menos de umas para as outras.",
            "Assim também ficam protegidas as pessoas que não podem ser vacinadas."
        )),
        ParteGuia("Quem se pode vacinar", listOf(
            "O Programa Nacional de Vacinação é gratuito e é para todos, crianças e adultos.",
            "Há vacinas para várias idades, desde o nascimento até à idade adulta."
        )),
        ParteGuia("O que pode sentir", listOf(
            "Pode ter dor ou vermelhidão no braço, febre baixa ou dor de cabeça. Costuma passar sem tratamento.",
            "As reações graves são muito raras.",
            "Fique 30 minutos na unidade de saúde depois da vacina."
        )),
        ParteGuia("Verdade ou mito", listOf(
            "As vacinas não causam autismo. O estudo que o dizia foi retirado.",
            "Levar várias vacinas no mesmo dia não aumenta as reações.",
            "Adiar vacinas deixa as crianças sem proteção."
        )),
        ParteGuia("Se tiver dúvidas", listOf(
            "Nas redes sociais há muita informação falsa sobre vacinas.",
            "Pergunte à sua equipa de saúde."
        ))
    ),
    "medicamento" to listOf(
        ParteGuia("A sua lista", listOf(
            "Leve sempre a lista de tudo o que toma, mesmo o que comprou sem receita e os suplementos.",
            "Escreva o nome, a dose e a hora de cada medicamento.",
            "Diga se tem alergias ou se já se sentiu mal com algum medicamento."
        )),
        ParteGuia("Tomar bem", listOf(
            "Confirme na receita o medicamento, a dose e a hora.",
            "Tome os comprimidos com água. Evite bebidas alcoólicas.",
            "Se se esquecer de uma toma, veja o folheto e não tome a dobrar.",
            "Não use medicamentos receitados a outra pessoa."
        )),
        ParteGuia("Guardar em casa", listOf(
            "Guarde cada medicamento na sua caixa, com o folheto.",
            "Escolha um local limpo e seco, sem luz direta nem calor.",
            "Mantenha-os longe das crianças e dos animais.",
            "Os que vão ao frio ficam dentro do frigorífico, longe da porta."
        )),
        ParteGuia("Sinais de alerta", listOf(
            "Tomar demasiado pode dar sono, confusão, enjoos, vómitos, diarreia, manchas vermelhas ou comichão.",
            "Se isto acontecer depois de tomar um medicamento, procure ajuda médica o mais depressa possível."
        )),
        ParteGuia("Antibióticos", listOf(
            "Tome só os que o médico receitou, na dose e nas horas certas.",
            "Não pare antes do fim, mesmo que se sinta melhor."
        )),
        ParteGuia("Medicamentos que sobram", listOf(
            "Não os deite no lixo, na sanita nem no lava-loiça.",
            "Junte-os num saco fechado e entregue-os na farmácia."
        ))
    ),
    "seguranca-doente" to listOf(
        ParteGuia("O seu papel", listOf(
            "Também pode ajudar a que os seus cuidados sejam seguros.",
            "Pergunte sobre a sua doença, o tratamento e os medicamentos até perceber bem."
        )),
        ParteGuia("Confirme quem é", listOf(
            "Leve sempre um documento de identificação com fotografia.",
            "Veja se os dados da pulseira estão certos.",
            "Diga o nome completo e a data de nascimento. Se houver um erro, avise logo."
        )),
        ParteGuia("Evitar quedas", listOf(
            "Use óculos, aparelho auditivo e calçado adequado, se precisar deles.",
            "Mantenha o chão limpo, seco e com boa luz.",
            "As camas e as cadeiras devem estar travadas. Peça ajuda para se levantar."
        )),
        ParteGuia("Proteger a pele", listOf(
            "Quem está muito tempo na mesma posição pode fazer feridas na pele.",
            "Mantenha a pele limpa e seca e os lençóis sem rugas.",
            "Mude de posição com ajuda, sem arrastar o corpo."
        )),
        ParteGuia("Avisar de uma falha", listOf(
            "Qualquer pessoa pode avisar de uma falha nos cuidados no site NOTIFICA, da Direção-Geral da Saúde.",
            "O aviso é confidencial e anónimo. Não serve para fazer reclamações."
        ))
    ),
    "primeiros-socorros" to listOf(
        ParteGuia("Ligar 112", listOf(
            "Ligue 112 se a pessoa ficou doente de repente ou teve um acidente grave.",
            "Diga onde está, o que aconteceu, quantas pessoas são e como estão.",
            "Responda com calma e deixe o seu número de telefone.",
            "Antes de se aproximar, veja se o local é seguro para si."
        )),
        ParteGuia("Desmaio", listOf(
            "Deite a pessoa com as pernas um pouco levantadas e desaperte a roupa.",
            "Veja se respira. Se não respira normalmente, ligue 112.",
            "Se respira mas não acorda, vire-a de lado e chame ajuda."
        )),
        ParteGuia("Engasgamento", listOf(
            "Incline a pessoa um pouco para a frente.",
            "Dê até 5 pancadas secas nas costas, entre as omoplatas.",
            "Se não resultar, ponha-se por trás, feche a mão acima do umbigo da pessoa e puxe 5 vezes, com força, para dentro e para cima.",
            "Vá trocando entre as pancadas e os puxões. Nunca faça os puxões a uma criança."
        )),
        ParteGuia("Queimaduras", listOf(
            "Arrefeça com água fria durante pelo menos 10 minutos.",
            "Tire anéis e relógios. Não tire a roupa que estiver colada à pele.",
            "Não ponha gelo, pasta de dentes, manteiga nem azeite.",
            "Se for moderada ou grave, ligue 112."
        )),
        ParteGuia("Feridas com sangue", listOf(
            "Carregue com força sobre a ferida, com um pano limpo, pelo menos 10 minutos.",
            "Se o pano ficar cheio de sangue, ponha outro por cima sem tirar o primeiro.",
            "Se houver um objeto espetado, não o tire."
        )),
        ParteGuia("Quedas e ossos partidos", listOf(
            "Não tente endireitar um braço ou uma perna que esteja torta.",
            "Não mexa em quem caiu de alto, teve um acidente de viação ou tem dores fortes no pescoço ou nas costas.",
            "Fique junto da pessoa e ligue 112."
        ))
    ),
    "testamento-vital" to listOf(
        ParteGuia("O que é", listOf(
            "É um documento onde escreve que cuidados de saúde quer, ou não quer, receber.",
            "Só é usado se um dia não conseguir dizer a sua vontade."
        )),
        ParteGuia("Quem pode fazer", listOf(
            "Qualquer pessoa maior de idade que viva em Portugal e tenha número de utente.",
            "Não pode estar impedida por doença mental."
        )),
        ParteGuia("Como se faz", listOf(
            "Preencha o formulário que está no Portal do Utente.",
            "Entregue-o no centro de saúde da sua área.",
            "Não paga nada."
        )),
        ParteGuia("Escolher alguém por si", listOf(
            "Pode indicar uma pessoa para decidir por si, se não conseguir falar.",
            "Chama-se procurador de cuidados de saúde."
        )),
        ParteGuia("Quanto tempo vale", listOf(
            "Vale durante 5 anos.",
            "Recebe um aviso 60 dias e 15 dias antes de acabar. Se quiser continuar, tem de repetir o processo.",
            "Ninguém pode ser prejudicado nos cuidados por ter ou não ter testamento vital."
        ))
    ),
    "ulceras" to listOf(
        ParteGuia("O que são", listOf(
            "São feridas que aparecem na pele de quem está muito tempo na mesma posição.",
            "Também se chamam escaras. Muitas podem ser evitadas."
        )),
        ParteGuia("Sinais de alerta", listOf(
            "Dor, pele vermelha, roxa ou pálida, mais dura ou mais quente, bolhas ou falta de pele.",
            "Se vir algum destes sinais, fale depressa com o enfermeiro de família."
        )),
        ParteGuia("Mudar de posição", listOf(
            "Não deixe passar mais de 3 horas sem mudar de posição. Sentado, evite mais de 2 horas seguidas.",
            "Levante a pessoa com um lençol dobrado. Não a arraste.",
            "Ponha uma almofada entre os joelhos e outra debaixo das pernas, para os calcanhares não tocarem na cama.",
            "Não use almofadas em forma de anel."
        )),
        ParteGuia("Cuidar da pele", listOf(
            "Veja a pele todos os dias.",
            "Lave com água morna, seque sem esfregar e ponha creme.",
            "Não massaje as zonas vermelhas.",
            "Mantenha os lençóis limpos, secos e esticados."
        )),
        ParteGuia("Alimentação", listOf(
            "Ofereça várias refeições pequenas ao longo do dia, e água.",
            "A sopa não substitui o prato principal.",
            "Peça conselho à sua equipa de saúde sobre a alimentação."
        ))
    ),
    "consulta-externa" to listOf(
        ParteGuia("Antes de vir", listOf(
            "Traga a lista completa dos medicamentos que toma.",
            "Traga os exames e análises recentes que fez fora do hospital.",
            "Se não puder vir, avise antes. O número da Consulta Externa está em «Contactos úteis»."
        )),
        ParteGuia("No dia da consulta", listOf(
            "Confirme a sua presença na máquina das senhas ou no atendimento.",
            "Guarde a senha e espere pela chamada. A ordem é a da hora marcada, não a da senha.",
            "No gabinete, confirme a sua identidade."
        )),
        ParteGuia("Antes de um exame", listOf(
            "Cada exame tem cuidados próprios. Leia o folheto que lhe deram.",
            "Alguns pedem jejum ou parar um medicamento. Só pare se lho disserem.",
            "Avise sempre se tem alergias e pergunte se deve trazer acompanhante."
        )),
        ParteGuia("Depois", listOf(
            "Se lhe pediram exames, tire uma nova senha no piso 0 para os marcar.",
            "Cumpra os cuidados que lhe explicaram."
        )),
        ParteGuia("Quando ir à urgência", listOf(
            "Depois de um exame aos pulmões, vá à urgência se tiver dor forte no peito ou nas costas, falta de ar ou muito sangue ao tossir.",
            "Se tirou líquido dos pulmões, vá também se tiver febre."
        ))
    ),
    "quedas" to listOf(
        ParteGuia("Porque acontecem", listOf(
            "A idade, a falta de força ou de equilíbrio, ver mal e alguns medicamentos aumentam o risco.",
            "Em casa, os perigos são o chão escorregadio, os tapetes soltos, a pouca luz e os objetos no chão."
        )),
        ParteGuia("Tornar a casa segura", listOf(
            "Prenda ou retire os tapetes e deixe o caminho livre.",
            "Tenha boa luz e uma luz de presença durante a noite.",
            "Ponha corrimão nas escadas e barras de apoio junto à sanita e no duche.",
            "As camas e cadeiras com rodas devem estar travadas."
        )),
        ParteGuia("Calçado e óculos", listOf(
            "Use calçado fechado, justo ao pé e com sola que não escorrega. Evite chinelos.",
            "Use os seus óculos.",
            "A bengala ou o andarilho têm de estar à sua altura. Treine antes de andar sozinho."
        )),
        ParteGuia("Levantar da cama", listOf(
            "Levante-se devagar.",
            "Sente-se com as pernas de fora e espere um pouco. Se tiver tonturas, volte a deitar-se.",
            "Só depois se ponha de pé, já calçado."
        )),
        ParteGuia("Mexer-se", listOf(
            "O exercício regular dá força e equilíbrio.",
            "Um exemplo: sentado numa cadeira firme, levante-se e volte a sentar-se devagar, várias vezes.",
            "Se tem falta de equilíbrio, faça os exercícios sentado ou apoiado, e com companhia. Pare se tiver dor."
        )),
        ParteGuia("Se cair", listOf(
            "Se conseguir, ponha-se de gatas, vá até um móvel firme e levante-se com apoio. Depois sente-se a descansar.",
            "Se tiver uma dor muito forte ou não se conseguir mexer, não tente levantar-se. Peça ajuda.",
            "Traga o telemóvel consigo. Se não o tiver, grite ou faça barulho para os vizinhos ouvirem."
        ))
    ),
    "cirurgia" to listOf(
        ParteGuia("Antes da cirurgia", listOf(
            "Vai a uma consulta para ver se está tudo bem para a cirurgia.",
            "Diga que doenças tem, que medicamentos toma e se tem alergias.",
            "Cumpra o que lhe disserem sobre o jejum, o banho e tirar anéis e outros adornos."
        )),
        ParteGuia("O consentimento", listOf(
            "O médico explica a cirurgia e os riscos, e pede-lhe para assinar um papel.",
            "Leia com calma. Pergunte tudo o que não perceber antes de assinar."
        )),
        ParteGuia("No dia", listOf(
            "Chegue à hora marcada.",
            "Veja se o nome e a data de nascimento da pulseira estão certos.",
            "Vão fazer-lhe as mesmas perguntas várias vezes. É para sua segurança."
        )),
        ParteGuia("A alta", listOf(
            "Se a cirurgia for sem internamento, costuma ir para casa no mesmo dia.",
            "Só pode sair acompanhado.",
            "Leve as indicações por escrito e pergunte a que sinais deve estar atento."
        )),
        ParteGuia("As primeiras 24 horas em casa", listOf(
            "Não fique sozinho.",
            "A primeira refeição deve ser leve.",
            "Não conduza, não trabalhe, não beba álcool e não assine documentos importantes."
        )),
        ParteGuia("Depois", listOf(
            "Atenda o telefone. Um enfermeiro liga no dia seguinte e ao fim de um mês.",
            "Siga as indicações do médico e do enfermeiro.",
            "Se tiver algum sinal de alerta, contacte a unidade onde foi operado."
        ))
    ),
    "urgencia" to listOf(
        ParteGuia("Quando ligar 112", listOf(
            "Ligue 112 se houver perigo de vida. Não espere.",
            "São exemplos: a pessoa não responde, tem dificuldade em respirar, dor no peito, muito sangue a sair ou uma queimadura grave.",
            "Ligue também se suspeitar de um AVC, se a pessoa continuar engasgada depois de a ajudar ou se houver um acidente com feridos."
        )),
        ParteGuia("Quando ligar para o SNS 24", listOf(
            "Se o problema não for uma emergência, ligue primeiro para o 808 24 24 24.",
            "Dizem-lhe se pode tratar-se em casa, ir ao centro de saúde ou ir à urgência.",
            "Assim evita esperas e o contacto com outras doenças."
        )),
        ParteGuia("Como funciona a urgência", listOf(
            "À chegada, um profissional vê a gravidade do seu caso e dá-lhe uma cor.",
            "Os casos mais graves são vistos primeiro, mesmo que cheguem depois.",
            "Com pulseira verde ou azul, pode ser enviado para uma consulta no centro de saúde."
        )),
        ParteGuia("Febre nas crianças", listOf(
            "Leve a criança à urgência se a temperatura na axila for igual ou superior a estes valores.",
            "Menos de 3 meses: 37,6 graus. Dos 3 aos 6 meses: 39 graus. Mais de 6 meses: 40 graus.",
            "Vá também se tiver febre com manchas na pele, lábios roxos ou muita irritação."
        )),
        ParteGuia("Outros sinais nas crianças", listOf(
            "Respira com dificuldade, desmaiou, teve uma convulsão ou está muito sonolenta.",
            "Não para de vomitar, quase não faz xixi ou chora sem lágrimas.",
            "Engoliu um medicamento, um produto tóxico, uma pilha ou um íman.",
            "Fala em suicídio.",
            "Esta lista não tem tudo. Em caso de dúvida, ligue para o SNS 24."
        ))
    ),
    "heparina" to listOf(
        ParteGuia("Para que serve", listOf(
            "A heparina ajuda a evitar ou a tratar coágulos no sangue.",
            "Dá-se todos os dias à mesma hora, com uma injeção na barriga.",
            "Peça ao enfermeiro para lhe mostrar como se faz antes de a dar sozinho."
        )),
        ParteGuia("Escolher o sítio", listOf(
            "Afaste-se pelo menos 5 centímetros do umbigo, cerca de três a quatro dedos.",
            "Um dia à direita, no outro à esquerda.",
            "Não injete em pele vermelha, com nódoas negras, feridas ou cicatrizes."
        )),
        ParteGuia("Dar a injeção", listOf(
            "Lave as mãos e deite-se. Desinfete a pele e deixe secar.",
            "Não tire o ar da seringa.",
            "Faça uma prega larga na pele, sem apertar. Meta a agulha toda, a direito, e injete devagar.",
            "Tire a agulha e só depois solte a prega. Não esfregue.",
            "Ponha a seringa num contentor próprio."
        )),
        ParteGuia("Cuidados", listOf(
            "É normal aparecerem nódoas negras no sítio da injeção.",
            "Se uma ferida não parar de sangrar, procure ajuda médica.",
            "Avise que toma heparina antes de tirar um dente ou de ser operado."
        )),
        ParteGuia("Se falhar uma dose", listOf(
            "Não dê uma dose a dobrar para compensar.",
            "Não pare o tratamento sem lhe dizerem."
        )),
        ParteGuia("Guardar", listOf(
            "Guarde as seringas na embalagem, abaixo de 25 graus.",
            "Não as ponha no frigorífico."
        ))
    ),
    "respiratoria" to listOf(
        ParteGuia("Para que serve", listOf(
            "Ajuda a respirar melhor, a soltar a expetoração e a aguentar mais esforço.",
            "Também ajuda a recuperar de uma cirurgia."
        )),
        ParteGuia("Antes de começar", listOf(
            "Fale primeiro com o seu profissional de saúde.",
            "Os exercícios podem não ser indicados se teve uma hemorragia há pouco tempo, costelas ou vértebras partidas, osteoporose, pressão alta dentro da cabeça ou uma doença do coração não controlada."
        )),
        ParteGuia("Quando tem falta de ar", listOf(
            "Sente-se e incline-se para a frente, com os cotovelos apoiados nas pernas ou numa mesa.",
            "Na cama, fique meio sentado, com almofadas na cabeça, nos braços e debaixo dos joelhos.",
            "Se não melhorar como é costume, peça ajuda. Se for grave, ligue 112."
        )),
        ParteGuia("Respirar com calma", listOf(
            "Inspire devagar pelo nariz e conte até 2.",
            "Deite o ar pela boca, com os lábios quase fechados, e conte até 3 ou 4.",
            "Repita 5 a 10 vezes, duas a três vezes por dia."
        )),
        ParteGuia("Soltar a expetoração", listOf(
            "Sente-se com as costas apoiadas e beba água ao longo do dia.",
            "Incline-se um pouco para a frente, cruze os braços sobre a barriga e inspire pelo nariz.",
            "Tussa 3 vezes enquanto aperta a barriga. Deite a expetoração num lenço e ponha-o logo no lixo.",
            "Se foi operado há pouco tempo, ampare a ferida com uma almofada."
        )),
        ParteGuia("Pare logo se sentir", listOf(
            "Mais falta de ar ou cansaço do que é costume.",
            "Dor ou aperto no peito, tonturas ou sensação de desmaio.",
            "Dor ou falta de força nas pernas, dor nos músculos que não passa, suor a mais ou febre acima de 38 graus.",
            "Fale com o seu profissional de saúde. Com dor no peito ou muita falta de ar, ligue 112."
        ))
    ),
    "envelhecimento" to listOf(
        ParteGuia("O que muda com a idade", listOf(
            "Ver e ouvir pior, ou falar com mais dificuldade, torna a conversa mais difícil.",
            "A memória também pode falhar. Um AVC ou uma demência podem afetar a fala."
        )),
        ParteGuia("Falar melhor", listOf(
            "Fale devagar, com frases simples e voz calma. Olhe para a pessoa.",
            "Desligue a televisão e evite o barulho.",
            "Faça uma pergunta de cada vez e repita se for preciso.",
            "Não grite e não fale como se fosse uma criança."
        )),
        ParteGuia("Saber ouvir", listOf(
            "Dê tempo para a pessoa responder. Não a interrompa nem a corrija.",
            "Se não percebeu, não finja. Peça para explicar de outra maneira.",
            "Se a pessoa não fala, use papel e caneta ou imagens.",
            "Em grupo, fale uma pessoa de cada vez."
        )),
        ParteGuia("Treinar a memória", listOf(
            "Diga três palavras e peça para as repetir.",
            "Vejam juntos fotografias da família e falem sobre elas.",
            "Façam palavras cruzadas, dominó ou cartas.",
            "Depois de um programa ou de uma notícia, faça perguntas sobre o que viram."
        )),
        ParteGuia("No dia a dia", listOf(
            "Mantenha as rotinas e peça ajuda em tarefas, como pôr a mesa ou ir às compras.",
            "Deixe os recados sempre no mesmo sítio, bem à vista.",
            "Passeiem ao ar livre."
        ))
    )
)

fun partesDoGuia(id : String) : List<ParteGuia> = partesDosGuias[id].orEmpty()

fun textoFonte(guia : GuiaLiteracia) : String =
    "Fonte: ULS de Barcelos/Esposende, guia «${guia.titulo}», ${guia.data}."

// o que o botão «Ouvir» lê
fun textoParaOuvir(guia : GuiaLiteracia) : String =
    (listOf("${guia.titulo}.", guia.resumo) + partesDoGuia(guia.id).flatMap { parte -> listOf("${parte.titulo}.") + parte.frases })
        .joinToString(" ")
