=== install | start | baixar,apk,fire tv,firestick,google tv,android tv,downloader,4200542,vega
# Instale o app na Fire TV ou na Android TV
Dois minutos com o app gratuito Downloader. Não é preciso conta.
## Qual aparelho você tem?
? Escolha seu aparelho para ver como instalar
= Fire TV
Alguns modelos novos da Fire TV usam o Vega OS em vez do Android. Apps Android como este não podem ser instalados neles.
1. Abra a loja de apps da TV e instale o **Downloader** (da AFTVnews).
2. Abra o Downloader e digite o código **4200542**. O arquivo do app é baixado.
3. A TV pede permissão. Permita [[Install unknown apps]] para o Downloader.
4. Escolha **Install** e depois **Open**.
**Onde fica a permissão?** Abra [[Settings > My Fire TV > Developer options > Install unknown apps]] e ative o Downloader. Se você não vir *Developer options*, abra [[My Fire TV > About]] e aperte OK sete vezes sobre o nome do aparelho.
= Google TV, Android TV ou box Android
1. Abra a loja de apps da TV e instale o **Downloader** (da AFTVnews).
2. Abra o Downloader e digite o código **4200542**. O arquivo do app é baixado.
3. A TV pede permissão. Permita [[Install unknown apps]] para o Downloader.
4. Escolha **Install** e depois **Open**.
**Onde fica a permissão?** Abra as configurações da TV e procure [[Apps > Security & restrictions > Unknown sources]]. Ative o Downloader. Os nomes variam um pouco entre as marcas.
= Celular ou tablet Android
Baixe o arquivo na [página de versões](https://github.com/Emrodev/IPVIO-Stream/releases/latest) no navegador, abra-o e permita a instalação.
= Fire TV com Vega OS
**O IPVIO não funciona aqui.** O Vega OS não é Android. Apps Android como este não podem ser instalados nele.
= TV Samsung (Tizen) ou TV LG (webOS)
**O IPVIO não funciona aqui.** Não existe versão para Samsung Tizen nem para LG webOS.
= Apple TV
**O IPVIO não funciona aqui.** Não existe versão para Apple TV.
! É preciso Android 7.0 ou mais recente.
Quer ter certeza do arquivo? [Verifique o APK](verify-apk).
Próximo passo: [adicione sua lista](add-playlist).

=== add-playlist | start | m3u,xtream,stalker,mac,login,link,url,portal,demo,adicionar lista,qual link,user agent,identificação,número de série,device id,países,organizar lista,drm,clearkey,widevine,incompleta
# Adicione sua lista
O IPVIO é apenas um player. Os canais vêm da sua própria lista.
! O app não tem canais, filmes nem séries, e não podemos lhe dar um link. O login você recebe do seu provedor de IPTV.
## O que o seu provedor lhe deu?
? Escolha o que você tem
= Um endereço da web (M3U)
1. Escolha [[Digitar aqui]] e depois [[Link M3U]].
2. Digite o endereço completo, com *http://* ou *https://*.
3. Escolha [[Adicionar]].
= Servidor, nome de usuário e senha (Xtream)
1. Escolha [[Digitar aqui]] e depois [[Xtream-Login]].
2. Digite o servidor, o nome de usuário e a senha. Letras maiúsculas fazem diferença.
3. Escolha [[Adicionar]].
= Endereço do portal e endereço MAC (Stalker)
1. Escolha [[Digitar aqui]] e depois [[Portal Stalker]].
2. Digite o endereço do portal e o endereço MAC, por exemplo *00:1A:79:12:34:56*.
3. Escolha [[Adicionar]].
O portal recusa o login? Abra [[Avançado]] e mude *Campos vazios: Automático* para *Campos vazios: Enviar vazio*. Faça isso só se o seu provedor exigir ou se o login falhar de outra forma.
= Um arquivo
Escolha [[Digitar aqui]] e depois [[Arquivo do aparelho]]. Se a sua TV não tiver seletor de arquivos, [envie o arquivo pelo celular](phone-setup).
= Ainda nada
Escolha [[Continuar sin lista]]. Abre-se uma demonstração com canais de exemplo, para você dar uma olhada antes. Nada é salvo.
{img:add-playlist|A tela Adicionar lista}
## Digitar demora demais?
Leia o código QR ao lado do formulário e [digite pelo celular](phone-setup). É o jeito mais fácil.
## Escolha só o que você precisa
O app pergunta quais países e categorias deve carregar. No começo tudo está selecionado: tire o que você não quer. Assim o app abre mais rápido e usa menos memória. Você pode mudar isso depois em [[Configurações > Listas > Escolher conteúdo]].
## Casos especiais
- **O seu provedor só aceita um certo app:** abra [[Avançado]] e mude a identificação para *Identificação: personalizada*. Mais tarde você a encontra em [[Configurações > Listas > Editar]].
- **Canais protegidos:** canais com ClearKey funcionam. Widevine e PlayReady não. Esses streams não podem ser baixados.
- **Coisa demais na lista:** [[Configurações > Listas > Organizar a playlist]] ajuda a organizar. [Como funciona](categories-languages)
- **Seu próprio servidor em casa:** [Jellyfin e Tvheadend](own-servers)
Não carrega? Vá para [A lista não carrega](playlist-not-loading).
[Aproveite o IPVIO ao máximo](best-setup)

=== best-setup | start | melhores configurações,dicas,truques,recomendado,primeiros passos,configurar,otimizar,personalizar,blog,como usar,perfil infantil,lista de passos
# Aproveite o IPVIO ao máximo
Configure o app uma vez, na ordem certa, e ele vai parecer feito para você.
! O IPVIO Stream não fornece nenhum conteúdo. Sem um provedor de IPTV não há canais, filmes nem séries. O app é apenas um reprodutor.
Você não precisa fazer tudo. Fique com o que gostar e pule o resto. Pouco tempo? Os passos 1 a 3 fazem a maior diferença.
## 1. Adicione sua lista e fique só com o que você assiste
Sem uma lista não há nada para ver, então [adicione-a primeiro](add-playlist). Depois, já faça uma limpeza. Quais idiomas você fala? Quais categorias você nunca vai abrir? Tudo o que você deixa de fora torna o app mais rápido e organizado.
- Mudou de ideia? Escolha de novo com [[Listas > Escolher conteúdo]] nas configurações.
- Oculte categorias avulsas em [[Configurações > Gêneros e categorias > Mostrar y ocultar categorías]], ou deixe [[Configurações > Listas > Organizar a playlist]] ajudar você.
- Defina de quanto em quanto tempo a lista é atualizada em [[Configurações > Listas > Atualizar automaticamente]]. Uma vez por dia é um bom começo.
## 2. Use o celular, não o controle
Ordenar, digitar e escolher favoritos é muito mais rápido no celular. Abra [[Busca pelo celular]] no fim do menu e leia o código QR. Não é preciso app. [Como conectar o celular](phone-setup)
{img:shots/29-phone-setup-s|Configuração no celular: listas, categorias, times favoritos e chaves de API}
## 3. Gosta de filmes e séries? Digite as chaves de API
As chaves são gratuitas e trazem pôsteres, descrições, notas e legendas. Muitos dos extras abaixo precisam da chave do TMDB. Digite-as no celular em [[Configuração > Chaves de API]] ou na TV em [[Configurações > Chaves de API]].
| Chave | O que você ganha |
| TMDB | Pôsteres, descrições, elenco, trailers, Discover e categorias inteligentes |
| OMDb | Notas do IMDb e do Rotten Tomatoes |
| OpenSubtitles, SubDL | [Legendas para baixar](find-subtitles) |
| MDBList | Mais notas, por exemplo do Metacritic e do Letterboxd |
Depois, reinicie o app uma vez. [Onde conseguir as chaves](posters-ratings)
## 4. Filmes e séries do seu jeito
- **Discover:** diga seu humor e quanto tempo você tem, e ele sugere títulos da sua própria lista. Ótimo para achar filmes que você nem sabia que tinha. Ligue em [[Configurações > Discover]].
- **Categorias inteligentes:** assaltos, prisão, viagens no tempo, slashers e muitas outras que os gêneros normais não têm. Elas ficam em [[Configurações > Gêneros e categorias > Categorias inteligentes]].
- **Títulos limpos:** [[Configurações > Gêneros e categorias > Limpar títulos]] oculta prefixos como *DE |* antes dos nomes.
- **Fã de anime?** Ligue a [[Área de anime]]. Ela ganha uma entrada própria no menu. A opção fica na página de categorias inteligentes.
- **Crianças em casa?** A [[Área infantil]], na mesma página, mostra só títulos infantis e para a família até a idade que você escolher.
- **Suas listas:** traga sua watchlist do Letterboxd ou sua MyAnimeList, ou conecte o Trakt, em [[Configurações > Importar e Trakt]].
- **Direto para as categorias:** não precisa das páginas iniciais de Filmes e Séries? Ligue [[Filmes e séries direto para as categorias]] em [[Configurações > Geral > Ao iniciar]].
{img:shots/13-discover-suggestion-s|O Discover sugere um título da sua lista}
! A área infantil não é um bloqueio. O resto do app continua aberto. Para uma área fechada, adicione um [perfil infantil](profiles-parental).
**A transmissão para o tempo todo?** Use o botão de download na página de um filme ou episódio e assista mais tarde sem pausas de carregamento. Baixe só o que você tem permissão para baixar e confira os termos do seu provedor.
## 5. Organize a TV ao vivo
1. No celular, abra [[Configuração > Categorias da Live TV]]. Leve suas categorias para o topo e oculte as outras.
2. Procure seus canais no celular e toque na estrela. Agora eles estão nos seus [favoritos](favorites). Na TV, segure **OK** sobre o canal.
3. Não precisa das categorias do próprio app para esportes, filmes, documentários, crianças, notícias e música? Desligue [[Categorias de gênero na Live TV]] em [[Configurações > TV ao vivo e guia > Canais]].
4. Na mesma página, [[Agrupar qualidades do mesmo canal]] decide se HD, FHD e 4K de um canal ficam em uma só linha.
5. Tem um endereço XMLTV próprio? Digite-o em [[Configurações > TV ao vivo e guia > Guia de programação]]. Ele preenche as lacunas do guia de TV.
6. Escolha quais botões do player aparecem, e em que ordem, em [[Configurações > TV ao vivo e guia > Controles]].
{img:shots/03-live-list-s|A lista de canais na TV ao vivo}
## 6. Monte o seu Sports Hub
Jogos ao vivo, calendário, ligas e tabelas em um só lugar. Ele fica muito bom quando mostra só o seu esporte.
1. Em [[Configurações > Sports Hub > Modalidades esportivas]], desligue todos os esportes que você não assiste. [[Competições]] faz o mesmo com ligas e copas separadas.
2. Abra o Sports Hub, vá até o seu time e escolha [[Adicionar aos favoritos]]. No celular, fica em [[Configuração > Times favoritos]].
3. Faça o mesmo com suas ligas favoritas.
4. Com [[Personalizar o Sports Hub]] você ordena as abas ou as oculta. [Tudo sobre o Sports Hub](sports-hub)
{img:shots/34-sports-favorites-s|Seus times e ligas no Sports Hub}
Não assiste a nenhum esporte? Oculte o Sports Hub no menu, veja o passo 8.
## 7. Ajuste som e legendas uma única vez
Tudo isso fica em [[Configurações > Áudio e legendas]].
- Escolha seu idioma em [[Faixa de áudio]]. Depois o app o seleciona sozinho.
- Prefere o original? Ligue [[Idioma original primeiro]].
- Quer sempre legendas? Coloque [[Legendas]] em [[Sempre ativado]] e escolha o idioma.
- Escolha tamanho, cor e fundo em [[Estilo das legendas]]. Você vê o resultado na hora.
## 8. Deixe bonito
Você vê o app todos os dias, então escolha algo de que goste.
- **Cores e estilo:** [[Configurações > Aparência e cores]]. Os [[Temas prontos]] mudam todo o visual de uma vez.
- **Menu:** oculte o que você nunca usa e ordene o resto em [[Configurações > Menu]].
- **Tela inicial:** escolha suas fileiras em [[Configurações > Personalizar início]].
{img:shots/24-design-colour-s|Aparência e cores com prévia ao vivo}
## 9. Alguns ajustes que valem a pena
- **Trailers:** em instalações novas eles estão desligados. Ligue para a tela inicial ou para a página de um filme ou série em [[Configurações > Geral > Trailer]].
- **Sem protetor de tela:** [[Manter a tela ativa ao navegar]], em [[Configurações > Geral > Controles]], mantém a TV ligada enquanto o app está aberto. Prático quando você sai da sala por um instante. Normalmente já vem ligado.
- **DNS e VPN:** você pode definir o seu próprio servidor DNS ou [usar uma VPN](vpn) em [[Configurações > Geral > DNS & VPN]]. A maioria das pessoas não precisa.
## 10. Várias TVs? Mantenha tudo igual
Conecte o Google Drive em [[Configurações > Backup > Google Drive]] e ligue *Live sync* em cada aparelho. Favoritos e histórico ficam iguais em todo lugar. [Como configurar o Google Drive](google-drive)
É isso. Bom proveito!

=== phone-setup | start | celular,código qr,controle,teclado,digitar,ler,código de 4 dígitos,smartphone,buscar,código de 6 dígitos,digitar com o celular,colar,ditar,botões coloridos
# Use o celular para digitar, pesquisar e controlar
Leia um código QR e o seu celular vira teclado e controle remoto. Não é preciso app no celular.
## Conectar
1. Confirme que o celular e a TV estão no **mesmo Wi-Fi**.
2. Na TV, abra [[Busca pelo celular]] no fim do menu. Em uma TV nova, use o código QR da tela *Adicionar lista*.
3. Leia o código QR com a câmera do celular.
4. Digite o **código de 6 dígitos** que aparece na TV. O celular o guarda até o app da TV ser reiniciado.
{img:phone-remote|O controle remoto no celular}
## O que você pode fazer lá
- **Controle:** setas, OK, volume, canais, pausa e saltos. Durante a reprodução você também pode mudar o áudio e as legendas ou buscar legendas on-line.
- **Busca:** encontre um filme, uma série ou um canal e inicie-o na TV.
- **Configuração:** adicione, edite e exclua listas, ordene e oculte categorias, digite chaves de API, defina os botões coloridos e mude o idioma.
## Digitar na TV com o teclado do celular
1. Conecte o celular uma vez, como acima.
2. Na TV, vá até um campo de texto, por exemplo a busca.
3. O celular mostra *Escrever com o celular*. Digite, cole ou dite, e escolha *Concluído*.
Senhas, chaves e endereços que já estão na TV nunca aparecem no celular. O que você digita os substitui. Um PIN só pode ser digitado com o controle da TV.
## Enviar uma lista pelo celular
Deixe a página do celular aberta depois de enviar a lista. Quando a TV perguntar pelo conteúdo, você escolhe ali mesmo.
! A conexão fica dentro da sua rede doméstica e não é criptografada. Não use em um Wi-Fi público.
A página não abre? Vá para [A página do celular não abre](phone-page).

=== remote-keys | start | controle,botões,teclas,pressão longa,manter ok,menu,trocar canal,atalho,números,botões coloridos,botão vermelho,verde,amarelo,azul,definir,personalizar botões,restaurar botões
# O que fazem os botões do controle remoto
O truque mais útil: mantenha OK pressionado. Ele abre um menu quase em todo lugar.
{remote}
## O truque: manter OK
Mantenha **OK** pressionado por meio segundo sobre um canal, um filme, uma categoria ou uma lista. Abre-se um menu com *Adicionar aos favoritos*, *Mover para cima* e mais. Se o seu controle tiver uma **tecla de menu**, ela também funciona.
## Enquanto a TV ao vivo está passando
| Tecla | O que acontece |
| Cima / Baixo | Canal anterior ou próximo |
| Esquerda | Lista de canais |
| Direita | Guia de TV |
| OK | Mostrar os controles |
| Manter OK ou apertar 0 | Voltar ao último canal |
| Números | Ir para esse número de canal |
| Vermelho, verde, amarelo, azul | Nada no começo. Você escolhe a função |
## Enquanto um filme está passando
| Tecla | O que acontece |
| Esquerda / Direita | Voltar ou avançar |
| OK | Pausar e continuar |
| Cima / Baixo | Mostrar os controles |
| 0 a 9 | Ir de 0 % a 90 % |
Para você, Cima e Baixo estão invertidos? Mude em [[Configurações > TV ao vivo e guia > Controles]].
## Dê a sua própria função aos botões
Os botões coloridos, OK segurado, as setas seguradas no player da TV ao vivo e botões como Info, Guia e Menu podem fazer o que você quiser.
1. Abra [[Configurações > Geral > Controle remoto]].
2. Escolha um botão, depois [[Pressionar]] ou [[Segurar]], e então a função. Por exemplo *Último canal*, *Modo anónimo ligar/desligar* ou *Informações técnicas (fixas)*.
3. Falta o seu botão? Escolha [[Adicionar tecla]] e aperte-o. Se nada acontecer, o aparelho reserva esse botão para si.
Você também pode definir os botões coloridos [no celular](phone-setup), em *Configuração*, *Teclas coloridas*. Só ali dá para escolher um canal ou uma categoria específica.
Segurar o botão não funciona no seu controle? Aperte duas vezes rápido. Isso conta como segurar.
! Algo parou de funcionar? Segure **Voltar** por 5 segundos no player. Todos os botões, menos os coloridos, voltam ao normal.
Nenhum botão grava. Para gravar, use o [botão de gravação do player](rewind-record).

=== favorites | watch | favorito,favoritos,coração,lista de canais,lista própria,ordenar,ordem,mover
# Salve favoritos e crie suas próprias listas de canais
Mantenha OK pressionado sobre um canal. Tudo começa aí.
## Adicionar um canal aos favoritos
1. Vá até o canal em **TV ao vivo**.
2. Mantenha **OK** pressionado.
3. Escolha [[Adicionar aos favoritos]].
Para um filme ou uma série, abra-o e escolha [[Adicionar aos favoritos]] na página dele.
{img:hold-ok-menu|O menu depois de manter OK sobre um canal}
## Ordenar seus favoritos
Mantenha **OK** pressionado sobre um favorito e escolha [[Mover para cima]] ou [[Mover para baixo]]. Cima e baixo do controle seguem essa ordem.
## Criar a sua lista
1. Mantenha **OK** pressionado sobre um canal e escolha [[Nova lista de canais …]].
2. Dê um nome à lista, por exemplo *Crianças* ou *Notícias*.
3. Em outros canais, mantenha **OK** pressionado de novo e adicione-os à lista.
## Favoritos ou Minha lista?
Os **favoritos** (coração) são o que você gosta, inclusive canais. **Minha lista** (marcador) serve para filmes e séries que você quer assistir depois.

=== tv-guide | watch | epg,guia,programação,horário,o que está passando,lembrete,recuperar,arquivo,lembrete automático,me lembre,gravar depois,evento,pay-per-view,ppv
# Abrir e usar o guia de TV
Veja o que está passando agora e depois, programe lembretes e assista a programas passados.
## Abrir o guia
Enquanto um canal está passando, aperte **Direita**.
Não aparece no menu? No início ele fica escondido. Mostre-o em [[Configurações > Menu]].
{img:tv-guide|O guia de TV}
## No guia
- **Esquerda / Direita:** programas anteriores e seguintes
- **Cima / Baixo:** canais
- **OK em um programa que está passando:** assistir
- **OK em um programa futuro:** programar um lembrete
- **Segurar OK em um programa futuro:** [gravar](rewind-record) ou lembrar sempre
- **OK em um programa passado:** assistir pelo arquivo, se o canal tiver
## Lembretes automáticos
O app pode lembrar você sozinho de um programa, um time ou uma liga.
1. No guia de TV, segure **OK** em um programa e escolha [[Lembrar automaticamente …]].
2. Ou digite nomes em [[Configurações > TV ao vivo e guia > Lembretes]].
O app só procura enquanto está aberto, e só no guia de TV carregado.
## Canais de eventos sem guia
Alguns canais têm o jogo e o horário no nome. Ligue [[Horários de eventos pelos nomes dos canais]] em [[Configurações > TV ao vivo e guia > Canais]]. O evento aparece então como um programa, e a TV ao vivo ganha a categoria *Eventos por horário*.
! O seu provedor decide quais canais têm arquivo e quantos dias ele cobre.
O guia está vazio ou errado? Vá para [O guia de TV está vazio ou errado](guide-empty).

=== rewind-record | watch | gravar,gravação,pausar,voltar,timeshift,buffer,usb,tecla vermelha,agendar gravação,timer,tempo de retrocesso,horas,fat32,4 gb,nas,webdav,gravação interrompida
# Pausar, voltar e gravar a TV ao vivo
Pare a TV ao vivo, volte um pouco ou guarde um programa para depois.
## Pausar e voltar
1. Abra [[Configurações > TV ao vivo e guia > Retroceder e gravar]].
2. Ligue [[Retroceder TV ao vivo]]. Em [[Tempo de retrocesso]] escolha de 30 minutos a 4 horas, ou deixe *Pelo tamanho do buffer* e escolha um [[Tamanho do buffer]]. 512 MB dão para cerca de 10 a 20 minutos em HD.
3. Agora você pode pausar um canal ao vivo e voltar com as teclas de retroceder.
4. [[Voltar ao vivo]] leva você de volta ao presente.
5. Para saltar longe, mostre os controles e suba até a barra com **Cima**. Segure Esquerda ou Direita e aperte OK. No celular, toque ou arraste a barra.
Uma hora precisa de cerca de 2 a 7 GB. Se o espaço ficar curto, você pode voltar menos. Com um pen drive ou cartão SD, escolha-o em [[Local do buffer]].
! Isso funciona com transmissões ao vivo normais, não com HLS. O buffer é apagado quando você troca de canal, fecha o player ou sai do app por 5 minutos. As gravações continuam.
## Gravar
1. Com um canal tocando, aperte **OK** e escolha o botão redondo [[Gravar]]. O botão vermelho do controle não grava.
2. O programa é gravado até o fim, conforme o guia de TV.
3. Você o encontra em [[TV ao Vivo > Gravações]].
Escolha um pendrive USB em [[Local de salvamento das gravações]], nas mesmas configurações.
! Gravar um canal enquanto você assiste a outro exige uma segunda conexão no seu provedor. As gravações na pasta do app são apagadas quando você o desinstala.
## Agendar uma gravação
1. No guia de TV, segure **OK** em um programa futuro e escolha [[Gravar]].
2. Se quiser, acrescente minutos antes e depois do programa.
3. Todas as gravações agendadas ficam em [[Configurações > TV ao vivo e guia > Retroceder e gravar]].
Deixe o aparelho ligado e o app aberto. Não testamos se um aparelho também grava em espera ou com o app fechado. Ainda não dá para agendar uma série inteira.
## Copiar gravações
Na mesma página você pode copiar gravações prontas para o Google Drive ou para uma [pasta de rede em casa](own-servers). A gravação no aparelho fica. Durante uma cópia para o Google Drive aparece uma notificação. O Android 15 limita quanto tempo uma cópia pode levar.
## Uma gravação para ou não começa
| Mensagem | O que fazer |
| Armazenamento quase cheio | Libere espaço ou escolha outro lugar |
| O arquivo atingiu o limite de 4 GB (FAT32) | O pen drive ou cartão está formatado em FAT32. Use o armazenamento interno ou um pen drive com outro formato |
| Não é possível gravar: menos de 300 MB livres no local de armazenamento | Apague gravações antigas ou use outro pen drive |
| não foi salva por completo (app ou aparelho desligado?) | Deixe o aparelho ligado durante a gravação |

=== audio-subtitles | watch | idioma,faixa de áudio,dublagem,original,legenda,cc,tamanho da letra,estilo,vários idiomas,idioma original,atraso,fora de sincronia
# Mudar o idioma e as legendas
Só para este filme, ou como padrão para tudo.
## Enquanto assiste
1. Mostre os controles: aperte **Cima** ou **Baixo** em um filme, **OK** na TV ao vivo.
2. Abra [[Áudio e legendas]].
3. Escolha a faixa de áudio e as legendas. O app lembra sua escolha para este título.
{img:audio-subtitles|Áudio e legendas no player}
## Defina seu padrão
Abra [[Configurações > Áudio e legendas]]. Escolha a sua faixa de áudio preferida, uma segunda opção e o idioma das legendas. Tamanho, cor e fundo das legendas também estão ali.
Prefere o original? Ligue [[Idioma original primeiro]]. Os filmes começam então no idioma original, se o seu provedor tiver.
## Um título em vários idiomas
Na página dele, [[Assistir]] inicia o idioma que melhor combina com você. Com [[Idioma]] você escolhe outro. Em uma série, segure **OK** nessa lista para escolher um idioma sem reproduzir. *Automático* desfaz a escolha.
## O som ou as legendas chegam cedo ou tarde demais
Abra [[Configurações]] no player e mude [[Atraso de áudio]] ou [[Atraso de legenda]]. Em canais ao vivo, o app corrige sozinho legendas com o relógio errado.
## Falta o seu idioma?
O fluxo só oferece o que o seu provedor colocou nele. Se não houver legendas, você pode [procurá-las online](find-subtitles).

=== find-subtitles | watch | subdl,opensubtitles,busca de legendas,sem chave,baixar legendas,limite diário,mudar termo de busca,episódio errado,apagar chave
# Buscar legendas online
O player pode buscar legendas na internet. Você precisa de uma chave gratuita, uma única vez.
## Configure uma vez
1. Crie uma conta gratuita no **subdl.com** e copie a sua **chave de API** na página da conta.
2. Na TV, abra [[Configurações > Chaves de API > Legendas]] e digite-a em *SubDL*. A chave é longa, então [use o celular](phone-setup).
3. Aperte [[Salvar e testar]]. Um *Chave válida* em verde quer dizer que funciona.
## Buscar
1. Enquanto o filme passa, abra [[Áudio e legendas]].
2. Escolha [[Buscar legendas online]].
3. Escolha um resultado. Da próxima vez, o app o carrega sozinho.
Resultados errados? Mude o termo de busca acima da lista, por exemplo para outro nome ou para *S02E05*. Você também pode buscar no [controle do celular](phone-setup).
## Se não funcionar
| Mensagem | O que fazer |
| Sem chave para a busca de legendas | Digite uma chave como descrito acima |
| Limite diário atingido | Espere até amanhã ou use o SubDL |
| Sem resultados | O serviço não tem legendas para este título ou idioma |
O OpenSubtitles também funciona, mas o acesso gratuito dele é bem limitado.

=== sports-hub | watch | esporte,futebol,jogos,placar,resultados,ao vivo,tabela,liga,time,alerta de gol,início,mata-mata,multijogos,filtro,ocultar resultados,spoiler
# Sports Hub: jogos, resultados e os seus canais
Veja qual jogo está passando agora, em qual dos seus canais, e abra com um toque.
! Placares e tabelas vêm de dados públicos, principalmente da ESPN. Podem atrasar ou faltar. Os jogos que você pode ver dependem da sua lista.
## Configurar
1. Em [[Configurações > Sports Hub > Modalidades esportivas]], desligue todo esporte que você não vê. [[Competições]] faz o mesmo com ligas e copas. Muitas das menores estão desligadas no começo, por exemplo boxe, dardos, rúgbi e MotoGP.
2. Abra o Sports Hub e adicione os seus times e ligas aos favoritos.
3. Escolha [[Personalizar o Sports Hub]]. Em [[Modelos]] você ajusta tudo em um passo, por exemplo [[Em direto primeiro]] ou [[Meus times]].
Gostava mais do hub de antes? Escolha [[Clássico]] em [[Configurações > Sports Hub > Visualização do Sports Hub]].
## Assistir a um jogo
- **OK em um jogo:** abre a página dele com lances, estatísticas e tabela. [[Assistir ao vivo]] inicia o canal.
- **Vários canais:** canais nos seus idiomas vêm primeiro. O app usa os seus idiomas de áudio e o idioma do app.
- **Canal errado ou nenhum?** Abra o jogo e escolha [[Vincular canal]].
- **Vários jogos ao mesmo tempo:** na aba *Ao vivo* escolha [[Multijogos]]. Cada jogo precisa de uma conexão própria no seu provedor.
- **Outros jogos enquanto você assiste:** abra *Jogos a decorrer* no menu do player da TV ao vivo. OK muda para o jogo.
## Mostrar só o que você pode ver
Abra o botão de filtro no alto do hub.
- [[Nos meus canais]] mostra só jogos que um dos seus canais transmite.
- [[Nas minhas línguas]] mostra só jogos em um canal nos seus idiomas.
- [[Guardar este filtro]] guarda a sua escolha com um nome. Um toque a traz de volta. Segure **OK** nela para renomear ou excluir.
A lista está vazia? Escolha [[Redefinir filtros]]. O app lê o idioma nos nomes do seu provedor, então ele pode faltar ou estar errado.
## Encontrar um time ou olhar para a frente
- **Busca:** a lupa no alto encontra times, competições, jogos e programas de esporte.
- **Semana inteira:** na aba *Calendário / Rodadas* mude [[Dia]] para [[Semana]].
- **Jogos de copa:** a página de uma copa ou torneio tem a aba [[Eliminatórias]] assim que essa fase começa.
- **Jogos equilibrados:** [[Emoção agora]] na visão geral mostra jogos equilibrados pouco antes do fim, por enquanto só NBA, NHL e futebol americano universitário.
## Lembretes e alertas de gol
1. Ligue [[Resultados ao vivo]] em [[Configurações > Sports Hub]]. Sem isso não há alertas.
2. Em [[Avisos]] escolha o que você quer saber. [[Lembrar-me]] define com que antecedência: 5, 10, 15 ou 30 minutos antes do início.
3. A competição precisa estar ligada. A liga própria de um time favorito conta sempre.
Jogos e programas marcados também lembram você com o app fechado. O aparelho precisa estar ligado, e o app precisa da permissão para notificações.
Os alertas chegam antes do gol na sua tela? Aumente [[Atraso]] na mesma página.
## Sem spoilers
Ligue [[Ocultar resultados]] em [[Configurações > Sports Hub > Separadores do Sports Hub]]. Isso vale também para a página de um jogo encerrado e para o controle no celular. [[Mostrar resultado]] mostra um único jogo. Manchetes nas notícias ainda podem revelar resultados.
## Se faltar algo
? O que está errado?
= Sem jogos ou sem placares
1. [[Resultados ao vivo]] está ligado em [[Configurações > Sports Hub]]?
2. A competição está ligada em [[Competições]]?
3. Algumas competições menores não têm minuto ao vivo e carregam devagar.
= Nenhum canal para um jogo
O app compara o jogo com o seu guia de TV e os nomes dos canais. O seu [guia de TV está vazio](guide-empty)? Então ele encontra menos. Você sempre pode usar [[Vincular canal]].
= Falta “Emoção agora”
Só aparece enquanto há um jogo equilibrado, e nunca com [[Ocultar resultados]] ligado.

=== live-tv | watch | tv ao vivo,lista de canais,buscar canal,canais novos,qualidade,hd,4k,logo,picture-in-picture,multitela,vistos recentemente,botões do player,anônimo,tela preta
# Aproveite mais a TV ao vivo
Encontre canais mais rápido e arrume o player do seu jeito.
## Encontrar um canal
- **Buscar na lista:** escolha [[Buscar canal]] acima da lista de canais. Várias palavras também funcionam, por exemplo *4K UK*. [[Fechar]] mostra a lista inteira de novo.
- **Só categorias ou só com replay:** use [[Só categorias]] e [[Só catch-up]] acima do campo de texto.
- **Canais novos:** a categoria [[Novo]] mostra o que o seu provedor adicionou nos últimos 7 dias. Ela só aparece quando há algo novo.
## Qualidades de um canal
[[Agrupar qualidades do mesmo canal]] junta HD, FHD e 4K de um canal em uma linha. Segure **OK** no canal para escolher outra qualidade. Com [[Qualidades de todas as categorias]] o menu também mostra as de outras categorias. As duas opções estão em [[Configurações > TV ao vivo e guia > Canais]].
## Logotipos e gêneros
Na mesma página:
- [[Completar logos dos canais]] completa logotipos que faltam. Para um único canal, segure **OK** nele e escolha [[Logo próprio]].
- [[Usar dados abertos de canais]] coloca mais canais nos gêneros e reconhece mais canais adultos.
As duas estão desligadas no começo e carregam listas do projeto livre iptv-org.
## Arrumar o player
- **Botões:** abra [[Configurações]] no player e escolha [[Organizar botões]]. OK pega um botão, Esquerda e Direita o movem, Cima o oculta.
- **Posição:** [[Posição dos botões]] em [[Configurações > TV ao vivo e guia > Controles]] leva os botões para a esquerda, o centro ou a direita.
- **Vistos recentemente:** oculte a linha com [[Mostrar “Assistidos recentemente”]] na mesma página.
- **Tela preta entre canais?** Deixe [[Manter a última imagem ao trocar de canal]] ligado em [[Configurações > Player > Fonte e qualidade]].
## Ver outra coisa ao mesmo tempo
- **Janela pequena sobre outros apps:** abra [[Configurações]] no player e escolha [[Picture-in-picture do Android]]. Ou ligue [[Picture-in-picture ao apertar Início]] em [[Configurações > Player > Fonte e qualidade]]. Nem todo aparelho tem isso.
- **Vários canais:** escolha [[Multi-telas]] na TV ao vivo. Cada canal precisa de uma conexão própria.
## Sem deixar rastros
O [[Modo anónimo]] está no menu do player e em [[Configurações > Armazenamento > Histórico]]. Enquanto está ligado, o app não guarda nada do que você vê ou busca. Ele termina quando você fecha o app.

=== movies-series | watch | filmes,séries,episódios,trailer,baixar,download,próximo episódio,continuar assistindo,temporadas,discover,offline,spoiler
# Filmes e séries: episódios, trailers e downloads
Pequenos ajustes para uma noite longa.
## Séries
- **Próximo episódio:** começa sozinho. Depois de três episódios sem apertar nada, o app pergunta [[Ainda está a ver?]]. Desligue isso com [[Perguntar após três episódios]] em [[Configurações > Player > Aberturas e próximo episódio]].
- **Sem espera entre episódios:** [[Pré-carregar o próximo episódio]] na mesma página está ligado no começo. Não funciona com portais Stalker.
- **Layout:** escolha [[Duas colunas]], [[Clássico]] ou *TIVIM8* em [[Configurações > Visualização > Página da série]].
- **Sem spoilers:** [[Ocultar imagens dos episódios]] na página da série cobre as imagens.
## Continuar assistindo
Segure **OK** em um título para tirá-lo da linha. [[Desfazer]] o traz de volta por alguns segundos.
## Trailers
Em instalações novas nenhum trailer começa sozinho. Ligue isso em [[Configurações > Geral > Trailer]]. Na tela inicial você também pode segurar **OK** em um título e escolher [[Trailer]]. Sem chave TMDB só há trailers se o seu provedor Xtream os enviar.
## Downloads
1. Abra o filme ou a série e escolha [[Baixar]].
2. Você o encontra no menu em [[Downloads]]. Ele toca sem internet.
3. Em [[Configurações > Downloads]] você escolhe o lugar, só Wi-Fi, e [[Excluir automaticamente]] após 14, 30 ou 90 dias.
Cada perfil tem os seus próprios downloads. Streams protegidos não podem ser baixados. Baixe só o que você tem permissão para guardar.
## Encontrar algo novo
- O **Discover** sugere títulos da sua lista. Com [[Gostei]] e [[Não gostei]] ele aprende o seu gosto. Você precisa de uma [chave TMDB](posters-ratings).
- **Detalhes ao navegar:** na TV, a grade mostra acima dos pôsteres o ano, o gênero, a nota e a descrição do título marcado.

=== posters-ratings | setup | tmdb,omdb,mdblist,chave de api,sem pôsteres,capas,imdb,nota,trailer,descrição,apagar chave,remover chave,trakt,letterboxd
# Obtenha pôsteres, descrições e notas
Faltam imagens? Duas chaves gratuitas resolvem isso.
## Você precisa disso?
Com um login Xtream, o app costuma receber imagens e descrições do seu provedor. Com um simples endereço M3U, normalmente não há nenhuma. Aí uma chave do TMDB ajuda.
## TMDB: pôsteres, elenco, trailers
1. Crie uma conta gratuita em [themoviedb.org](https://www.themoviedb.org/signup) e entre.
2. Abra sua foto de perfil, depois **Settings > API**, e solicite uma chave para uso pessoal.
3. Copie a **API Key** de 32 caracteres. Não o *Read Access Token*, que é longo.
4. Na TV, abra [[Configurações > Chaves de API]], digite-a em *TMDB* e aperte [[Salvar e testar]].
5. Reinicie o app uma vez.
## OMDb: notas do IMDb e do Rotten Tomatoes
1. Solicite uma chave **GRATUITA** em [omdbapi.com](https://www.omdbapi.com/apikey.aspx).
2. Clique no **link de ativação** do e-mail. Sem ele, a chave não funciona.
3. Digite-a em *OMDb* em [[Configurações > Chaves de API]].
## Mudar ou apagar uma chave
As chaves aparecem como texto, então você pode conferi-las. O **X** vermelho atrás de uma chave a apaga.
! Digitar chaves com o controle não tem graça. [Abra a página no celular](phone-setup) e cole-as. As chaves ficam no seu aparelho.

=== categories-languages | setup | ocultar,categorias,idioma,filtro,grupos,muitos canais,estrangeiro,gêneros,organizar,limpar,prefixo,ordenar,mais novos primeiro,infantil,anime,categorias inteligentes,urdu,bengali,português
# Oculte as categorias e os idiomas que você não usa
Milhares de canais estrangeiros? Deixe só os seus.
## Carregue só os seus idiomas
1. Abra [[Configurações > Gêneros e categorias > Idiomas do conteúdo]].
2. Desligue os idiomas que você não precisa, ou escolha [[Apenas meu idioma]].
3. A lista é carregada de novo. Agora ela é menor e mais rápida.
O app lê o idioma nos nomes das categorias, por exemplo *TR |*. Nomes que ele não conhece continuam visíveis.
## Organizar tudo de uma vez
1. Abra [[Configurações > Listas]] e escolha [[Organizar a playlist]].
2. Responda às perguntas: países da TV ao vivo, categorias que são só linhas divisórias, nomes legíveis, canais repetidos, logotipos.
3. Nada muda antes de você escolher [[Aplicar]]. [[Desfazer a organização]] traz tudo de volta.
## Ocultar categorias separadas
Abra [[Configurações > Gêneros e categorias > Mostrar y ocultar categorías]]. Procure um nome, por exemplo *Esporte*, e desligue ou ligue todos os resultados de uma vez. Funciona na hora.
Com muitas categorias é mais rápido [no celular](phone-setup), em *Setup*.
{img:hide-categories|Show and hide categories}
## Ordenar por gênero
[[Gêneros automáticos]] organiza filmes e séries em Drama, Comédia, Anime e assim por diante. Precisa de uma [chave do TMDB](posters-ratings) e leva alguns minutos na primeira vez.
## Categorias inteligentes, anime e infantil
Em [[Configurações > Gêneros e categorias > Categorias inteligentes]] você encontra coleções como assaltos ou viagens no tempo. [[Área de anime]] e [[Área infantil]] ganham um item próprio no menu. Todas precisam de uma chave TMDB, e o app pergunta antes de carregar qualquer coisa.
## Nomes mais curtos
[[Configurações > Gêneros e categorias > Limpar títulos]] oculta marcas como *DE |* ou *NF -* na frente dos nomes. Você pode acrescentar as suas.
## Ordenar títulos
- **Uma categoria:** use o botão [[Esta categoria]] acima dos pôsteres. [[Como nas outras]] desfaz isso.
- **Todas as categorias:** abra as configurações rápidas no cabeçalho e use [[Ordenação dos títulos]]. [[Ordem das categorias]] ordena os nomes das categorias.

=== design-menu | setup | cor,tema,tamanho do texto,fonte,maior,barra lateral,menu,ordem,tela inicial,cortado,overscan,ícone do app,logo,designs prontos,estilo dos cartões,página da série,restaurar configurações
# Mude a aparência, o tamanho do texto e o menu
Deixe maior, mais calmo ou simplesmente do seu jeito.
| Você quer | Vá para |
| Deixar tudo maior ou menor | [[Configurações > Aparência e cores > Tamanho da interface]] |
| Mudar as cores | [[Configurações > Aparência e cores > Tema de cores]] |
| Escolher um estilo mais calmo | [[Configurações > Aparência e cores > Estilo]] |
| Mudar todo o visual de uma vez | [[Configurações > Aparência e cores > Temas prontos]] |
| Escolher outro ícone do app | [[Configurações > Aparência e cores > Ícone do app]] |
| Mudar o layout da página da série | [[Configurações > Visualização > Página da série]] |
| Ter cartões de canais coloridos | [[Configurações > TV ao vivo e guia > Canais > Estilo dos cartões]] |
| Corrigir uma imagem cortada na borda | [[Configurações > Aparência e cores > Calibrar bordas da tela]] |
| Ordenar ou ocultar itens do menu | [[Configurações > Menu]] |
| Escolher as fileiras da tela inicial | [[Configurações > Personalizar início]] |
| Mover o menu para a direita ou para o alto | [[Configurações > Menu > Posição]] |
{img:design|Aparência e cores}
Designs prontos: 8 completos mudam cores, fonte e estilo, 15 mudam só as cores. Alguns aparelhos só mostram o ícone novo depois de reiniciar.
## Algo deu errado?
Cada página de configurações tem [[Restablecer esta página]] embaixo. Isso restaura todas as configurações daquela página e nenhuma outra. [[Configurações > Restablecer todo]] faz isso em todas as páginas. Suas listas, favoritos e histórico ficam.

=== profiles-parental | setup | crianças,filhos,pin,adultos,18,perfil,quem está assistindo,bloqueio,perfil infantil,controle dos pais,foto do perfil,pin esquecido,classificação indicativa,perfil principal
# Perfis e controle parental
Favoritos separados para cada pessoa, e um PIN para conteúdo adulto.
## Adicionar um perfil
1. Abra [[Configurações > Perfis]] e escolha [[Adicionar perfil]].
2. Ligue [[Perguntar ao iniciar: quem está assistindo?]] se o app deve perguntar toda vez.
3. Com [[Escolher imagem]] você dá uma imagem ao perfil.
Cada perfil tem o seu próprio histórico, favoritos, downloads e controle dos pais. O Trakt também é conectado por perfil. A lista é a mesma para todos. Excluir um perfil apaga todos os dados dele.
## Adicionar um perfil infantil
Um perfil infantil mostra só filmes e séries até a idade que você escolher e os canais que você selecionar. Não há menu nem configurações.
1. Digite uma [chave TMDB](posters-ratings). Sem ela, o app não conhece a classificação por idade.
2. Abra [[Configurações > Perfis]] e escolha [[Adicionar perfil infantil]]. Escolha a idade máxima.
3. Defina um PIN para o perfil principal, se ele não tiver. **Anote-o.**
4. Escolha [[Permitir classificações indicativas]] e depois [[Escolher canais para crianças]].
Para sair, escolha [[Sair do perfil infantil]] e digite o PIN do perfil principal. Isso vale também depois de reiniciar.
! Esqueceu o PIN? A única saída é apagar os dados do app nas configurações do aparelho e depois restaurar um [backup](backup-transfer). Por isso, faça um antes. O perfil infantil bloqueia só este app, não a TV.
## Ocultar conteúdo adulto
1. Abra [[Configurações > Controle parental]].
2. Ligue [[Ocultar conteúdo adulto]].
3. Escolha [[Definir PIN]] para que ninguém consiga desligar de novo.
! O filtro procura palavras como *XXX*, *Adult* ou *18+* nos nomes. Ele não pega tudo. Confira você mesmo antes de as crianças usarem o app.
## Bloquear os outros perfis
Dê um PIN ao seu próprio perfil com [[Adicionar PIN]]. Ele só poderá ser aberto com esse PIN. O app deve pedi-lo a cada início? Ligue [[Sempre pedir o PIN ao iniciar]].

=== boomer-mode | setup | simples,fácil,pais,avós,idosos,blocos grandes,sair,preso,modo simples,boomer mode,modo para idosos,pin esquecido
# Modo simples: muito fácil para pais e avós
Blocos grandes, sem menu, sem busca. Você configura, eles só escolhem. Nas versões anteriores ele se chamava *Boomer Mode*.
## Configurar
1. Abra [[Configurações > Modo simples]].
2. Use [[Selecionar canal]] para escolher os canais. Sem escolha, mostram-se os seus favoritos.
3. Escolha filmes e séries e o tamanho dos blocos.
4. Comece com [[Iniciar o modo simples]].
{img:boomer-mode|O modo simples}
## Como sair
Escolha [[Sair do modo simples]] bem embaixo, ou segure **Voltar por 10 segundos**. Se [[PIN ao sair]] estiver ligado, digite o seu PIN. No celular, toque e segure o título no alto.

=== autostart | setup | iniciar com a TV,ligar,abrir automaticamente,permissão,último canal,canal inicial,exibir sobre outros apps,adb,nenhuma página de configuração
# Abra o app quando a TV ligar
E vá direto para o seu canal, se quiser.
## Iniciar com a TV
1. Abra [[Configurações > Geral > Ao iniciar]] e ligue [[Abrir ao ligar o dispositivo]].
2. Se faltar uma permissão, escolha [[Abrir configurações]] e permita *Exibir sobre outros apps* para o IPVIO Stream.
3. Nada se abre? Escolha [[Instruções]]. O app mostra então o caminho à mão, com um comando para o computador (adb).
4. Volte ao app. Ele verifica a permissão sozinho.
! Alguns aparelhos, por exemplo alguns modelos da Fire TV, ainda bloqueiam isso. O app não consegue mudar isso.
## Iniciar com um canal
- **O último canal:** ligue *Reproduzir último canal ao iniciar* em [[Configurações > Geral]].
- **Sempre o mesmo canal:** mantenha **OK** pressionado sobre o canal e escolha [[Definir como canal de início]].

=== vpn | setup | vpn,wireguard,kill switch,conf,endereço ip,dns,reconectar,vpn desconectada,túnel
# Usar uma VPN no app
Envie o tráfego pelo seu provedor de VPN, com o seu próprio arquivo WireGuard.
## Configurar
1. Baixe um **arquivo WireGuard** (.conf) do seu provedor de VPN. Arquivos OpenVPN não funcionam.
2. Abra [[Configurações > Geral > DNS & VPN]].
3. Escolha [[Escolher arquivo WireGuard]], ou [[Iniciar importação via Wi-Fi]] para enviar o arquivo pelo celular.
4. Escolha [[Conectar VPN]] e aceite a pergunta do Android.
! O app não contém um serviço de VPN. Não o testamos em todos os aparelhos.
## Duas chaves úteis
- [[Ligar ao abrir a app]]: o app se conecta sozinho a cada início.
- [[Kill switch]]: sem a VPN, este app não usa internet. Ele cobre só este app, não players externos, outros apps nem o aparelho.
As duas estão desligadas no começo. Funcionam melhor juntas.
## Se algo não funcionar
? O que a TV mostra?
= “VPN desligada”
O seu tráfego não passa mais pela VPN. Muitas vezes outro app de VPN assumiu, porque o Android permite só um por vez. Feche-o e escolha [[Ligar novamente]].
= “O servidor VPN não responde”
O app está sem internet no momento.
1. Escolha [[Ligar novamente]].
2. Ainda nada? O servidor está fora do ar ou o arquivo é antigo. Baixe do seu provedor de VPN um arquivo para outro servidor.
= “O nome do servidor VPN não foi encontrado”
Verifique a internet da TV. Se outros apps funcionam, baixe um arquivo novo do seu provedor de VPN.
= “VPN não ligada”
O kill switch bloqueia a internet do app. Escolha [[Ligar novamente]], ou [[Continuar sem VPN]] se você não precisa dela agora.
= “Não foi possível ligar a VPN. Ver Configurações > Geral > DNS & VPN.”
O app não conseguiu se conectar ao iniciar. Abra a página e escolha [[Conectar VPN]]. Talvez o Android peça a permissão de novo.
= O app avisa que o arquivo não envia todo o tráfego pela VPN
O arquivo cobre só uma parte do tráfego. O kill switch não protege por completo nesse caso. Peça ao seu provedor de VPN um arquivo para todo o tráfego.
= Sem vídeo, listas ou imagens com o kill switch ligado
A VPN não está conectada. Vídeos de um servidor em casa também não tocam nesse caso. Gravações e atualizações com o app fechado também param.

=== own-servers | setup | jellyfin,tvheadend,nas,webdav,pasta de rede,smb,servidor em casa,servidor de mídia,servidor próprio
# O seu próprio servidor: Jellyfin, Tvheadend, pasta de rede
Só para quem tem um servidor em casa, por exemplo em um computador ou NAS.
Você encontra tudo em [[Configurações > Listas > Servidores próprios]].
! Estas funções não foram testadas com todos os servidores. [Avise a gente](report-problem) se algo não funcionar.
## Jellyfin: os seus próprios filmes e séries
1. Escolha [[Abrir Jellyfin]].
2. Digite o endereço, por exemplo *192.168.1.10:8096*, e o seu nome e senha.
3. Escolha um filme ou episódio. Ele começa de onde você parou no servidor.
O app só lê: o seu progresso não volta para o Jellyfin.
## Tvheadend: TV por antena, cabo ou satélite
Adicione a lista de canais do Tvheadend como lista M3U, por exemplo *http://192.168.1.10:9981/playlist/channels*. O guia de TV vem sozinho. Login com nome e senha não é aceito.
## Pasta de rede para gravações
1. Escolha [[Configurar pasta]].
2. Digite o endereço WebDAV, por exemplo *http://192.168.1.10/webdav/recordings*, e o login.
3. Com [[Copiar gravações automaticamente]] cada gravação pronta é copiada, só em Wi-Fi ou LAN.
Compartilhamentos do Windows (SMB) não funcionam. Com *http* em vez de *https*, login e gravação passam pela sua rede sem criptografia.

=== backup-transfer | setup | backup,restaurar,TV nova,mover,segundo aparelho,transferir,exportar,senha do backup,criptografado,restaurar listas,senha esquecida,pen drive
# Leve tudo para uma TV nova
Leve listas, favoritos e histórico com você. Não é preciso conta.
## Na TV antiga
1. Abra [[Configurações > Backup > Celular (Wi-Fi)]].
2. Escolha [[Iniciar transferência via Wi-Fi]] e leia o código QR com o celular.
3. Quer levar as listas junto? Na TV, escolha [[Liberar playlists com senha]] e digite uma senha de pelo menos 8 caracteres.
4. Baixe o backup no celular.
## Na TV nova
1. Instale o app. Na tela *Adicionar lista* escolha [[Restaurar backup]] e depois [[De um celular ou computador (Wi-Fi)]].
2. Envie o arquivo pelo celular. Se ele tiver listas, digite a senha na TV. O app reinicia e está tudo lá.
Uma tela inicial vazia também oferece [[Restaurar backup]], e mais tarde você o encontra em [[Configurações > Backup]]. Para um pen drive, use ali a aba [[Arquivo]].
{img:backup|A página de backup}
! Sem a senha, ninguém consegue abrir as listas do backup. Versões anteriores à 1.7 não as restauram de um arquivo assim. Backups antigos não são criptografados e contêm as suas senhas. Não os envie a ninguém.
## O que não está no backup
O PIN do controle dos pais, a chave MDBList, as gravações, os downloads e o ícone do app. O endereço do seu próprio guia de TV está só no backup criptografado do Google Drive.
Quer que várias TVs fiquem sempre sincronizadas? Use o [Google Drive](google-drive).

=== google-drive | setup | sincronizar,nuvem,google,várias TVs,sincronização ao vivo,senha,aparelhos,backup diário,backup automático,sincronizar listas,sincronizar configurações,desfazer sincronização
# Mantenha várias TVs sincronizadas com o Google Drive
Favoritos e histórico acompanham você de cômodo em cômodo.
## Conectar
1. Abra [[Configurações > Backup > Google Drive]].
2. Escolha [[Conectar com o Google]]. A TV mostra um código.
3. No celular, abra **google.com/device**, digite o código e confirme.
4. Ligue *Live sync*.
5. Faça o mesmo em cada TV.
*Live sync* e [[Cópia de segurança automática diária]] são duas chaves separadas. O backup diário parou depois de uma atualização? Ligue-o de novo.
## Sincronizar mais que favoritos e histórico
Em [[Sincronizar mais áreas]] você também pode ligar as listas e logins, as suas próprias listas, as categorias ocultas, a ordem, o guia de TV, os perfis e as configurações. Faça isso em cada TV.
- As mudanças de outros aparelhos valem a partir do próximo início. Com [[Reiniciar agora]] é na hora.
- Algo deu errado? Escolha [[Desfazer as últimas alterações aplicadas]].
- A sincronização nunca exclui listas ou perfis.
## E as listas?
As listas e as chaves de API só são salvas se você quiser. Elas são criptografadas com uma **senha de sincronização** de pelo menos 8 caracteres. Use a mesma senha em todos os aparelhos.
! Se você esquecer a senha de sincronização, as listas no Drive não podem mais ser lidas. Nem por nós.
O app só enxerga a pasta própria *IPVIO Stream Sync* no seu Drive.

=== playlist-not-loading | fix | carregando,falhou,401,403,404,512,884,tempo esgotado,servidor não encontrado,xtream,stalker,interrompido,incompleta,faltam títulos após carregar,429,458
# A lista não carrega
A mensagem na TV já diz muita coisa.
## O que a TV mostra?
? Escolha sua mensagem
= Acesso negado (401 ou 403) {401 403}
O servidor não aceita o seu login.
1. Confira nome de usuário e senha letra por letra. Letras maiúsculas fazem diferença.
2. Confira se a sua assinatura ainda está ativa.
3. O login funciona em outro app? Então [informe-nos](report-problem). Alguns provedores bloqueiam certos apps.
Ainda recusado? Alguns provedores só aceitam uma certa [identificação](add-playlist). Em um portal Stalker, tente *Campos vazios: Enviar vazio*.
= Não encontrado (404) ou servidor não encontrado {404 dns}
O endereço está errado ou desatualizado.
1. Procure erros de digitação, espaços e uma porta que falta, como *:8080*.
2. Peça ao seu provedor o endereço atual.
= 512 ou conexão recusada {512 refused}
O servidor recusa você. Normalmente o endereço está antigo ou bloqueado. Peça ao seu provedor o endereço atual.
= Tempo esgotado, sem conexão ou 5xx {timeout 5xx}
1. Abra outro app, por exemplo o YouTube, para testar a sua internet.
2. Reinicie o roteador e a TV.
3. Se a internet funciona, o provedor tem um problema. Tente de novo em uma hora.
= O provedor limita as conexões (429, 458, 509) {429 458 509}
1. Feche o IPVIO e os outros players em todos os seus aparelhos.
2. Espere um minuto e carregue a lista de novo.
= O certificado não confere, ou a conexão segura falhou {tls}
Peça ao seu provedor o endereço atual. Confira também se a data e a hora da TV estão corretas.
= Grande demais para a memória deste aparelho {memory}
Carregue menos idiomas. O app oferece isso diretamente em *Escolher idiomas*. Mais em [Ocultar categorias e idiomas](categories-languages).
= Pouco espaço livre {storage}
Apague os apps que você não usa na TV e tente de novo.
= O portal não devolveu canais {portal empty}
Confira o endereço MAC com o seu provedor. Ele costuma começar com *00:1A:79*.
= A lista chegou incompleta
O provedor enviou só uma parte da lista.
1. Feche o app em outros aparelhos que usam o mesmo login.
2. Espere alguns minutos e carregue a lista de novo.
3. Ainda incompleta? Exclua a lista e adicione-a de novo. O app começa então do zero.
= Carrega para sempre
Listas grandes podem levar vários minutos na primeira vez. Se nada acontecer por muito tempo, cancele e escolha só os seus idiomas e categorias.
## Ainda nada?
Teste o login em outro aparelho. Se falhar lá também, só o seu provedor pode ajudar.

=== channel-not-playing | fix | canal,tela preta,não inicia,conexão perdida,tentando de novo,máximo de conexões,401,403,458,offline,imagem congelada,outro aparelho,drm,widevine,tentar de novo,outra fonte,com defeito,kill switch
# Um canal ou filme não toca
Primeiro descubra se é um canal só ou todos.
## O que está acontecendo?
? É um canal ou tudo?
= Só este canal ou filme
Provavelmente ele caiu no provedor.
1. Espere alguns minutos e tente de novo.
2. Mantenha **OK** pressionado sobre o canal e escolha outra [[Qualidade]], se houver.
3. Escolha [[Recarregar]] em [[Configurações > Listas]]. O provedor pode ter mudado o endereço.
= Todos os canais
1. Teste a sua internet com outro app.
2. Está assistindo em outro aparelho? Muitas assinaturas permitem só **uma conexão**. Pare lá e espere um minuto.
3. Confira se a sua assinatura venceu: [[Configurações > Listas]] mostra a data se o seu provedor a enviar.
4. Há uma VPN ligada? Desligue para testar, ou ligue se o seu provedor exigir. Com o [kill switch](vpn) ligado, nada toca enquanto a VPN não estiver conectada.
5. Erro 403 em todos os canais, mas a lista carrega? [Instale a versão mais recente](update-fails). Se continuar, defina uma [identificação](add-playlist) que o seu provedor aceite.
= Os filmes funcionam, a TV ao vivo não
Muitas vezes todas as conexões estão em uso. Desligue a [[Prévia ao vivo na tela inicial]] em [[Configurações > Player > Rede e taxa de quadros]]. Ela usa uma segunda conexão.
= Tem som, mas a tela fica preta
Seu aparelho pode não suportar este formato de vídeo. Tente uma [[Qualidade]] mais baixa. Se você ligou *Tunneled playback*, desligue de novo.
= Fica dizendo "Connection lost, retrying"
O fluxo está caindo. Vá para [A imagem trava ou para](buffering).
= Aparece “Outro dispositivo pode estar usando a conexão – tentando novamente …”
1. Pare outros aparelhos que usam o mesmo login.
2. Espere. O app tenta de novo sozinho, com pausas mais longas.
= A imagem congela e o som continua
O app reinicia a imagem sozinho. Se acontecer muito, escolha uma [[Qualidade]] mais baixa.
= O canal é protegido (DRM)
Canais com ClearKey funcionam. Widevine e PlayReady não, e o app não pode mudar isso.
= O canal tem um sinal de aviso ou sumiu
Ele falhou várias vezes. Com [[Configurações > Player > Fonte e qualidade > Testar de novo os canais com falha]] o app testa esses canais uma vez por semana. Deixe desligado se o seu login permite só uma conexão e você usa vários aparelhos.
= Sem imagem ou com muitos travamentos mesmo com internet rápida
Ligue [[Configurações > Player > Fonte e qualidade > Decodificador FFmpeg para vídeo H.264]]. Só funciona em aparelhos que têm esse decodificador.
## Qual mensagem a TV mostra?
? Escolha sua mensagem
= Acesso negado (401 ou 403) {401 403}
1. Confira sua assinatura. Ela pode ter vencido: [[Configurações > Listas]] mostra a data se o seu provedor a enviar.
2. Confira nome de usuário e senha. O provedor deu dados novos? Então troque-os na lista.
3. Desligue a VPN para testar, ou ligue se o seu provedor precisar.
= Este canal ou título recusa o acesso (403) {geo}
Seu login está certo. Este costuma estar disponível só em alguns países ou só no site da emissora. Tente outro canal. Se também falhar, veja *Acesso negado*.
= Não existe mais (404 ou 410) {404 410}
O provedor o removeu ou mudou de lugar. Escolha [[Recarregar]] em [[Configurações > Listas]] e tente de novo.
= Máximo de conexões atingido (429, 458, 509) {429 458 509}
1. Feche o IPVIO e os outros players em todos os seus aparelhos.
2. Espere um minuto e tente de novo.
3. Acontece com frequência? Desligue a [[Prévia ao vivo na tela inicial]] em [[Configurações > Player > Rede e taxa de quadros]]. Ela usa uma segunda conexão.
= O servidor recusa a conexão (512) {512}
O endereço do servidor costuma estar antigo ou bloqueado. Peça ao seu provedor o endereço atual.
= O provedor tem um problema (500 a 599) {5xx}
Aqui você só pode esperar. Tente mais tarde ou escolha outro canal.
= Sem conexão com o provedor {timeout}
1. Abra outro app, por exemplo o YouTube, para testar a sua internet.
2. Reinicie o roteador e a TV.
3. A internet funciona? Então o servidor do provedor está fora do ar. Tente mais tarde.
= O certificado não confere {tls}
Peça ao seu provedor o endereço atual. Confira também se a data e a hora da TV estão corretas.
= Este aparelho não consegue tocar o formato, ou o fluxo está com defeito {format}
1. Mantenha **OK** pressionado sobre o canal ou título e escolha uma [[Qualidade]] mais baixa, por exemplo HD em vez de 4K.
2. Se você ligou *Tunneled playback*, desligue de novo.
3. Tente outro canal. Se só este falha, o fluxo está quebrado no provedor.
= O portal não devolveu um endereço de reprodução {portal}
Espere alguns minutos e tente de novo. Se continuar, pergunte ao seu provedor se o seu endereço MAC ainda está ativo.
! A sua mensagem não está aqui? Veja [O que significam as mensagens de erro](error-messages).
## Os botões abaixo da mensagem
| Botão | O que faz |
| Tentar novamente | Inicia o canal ou título de novo |
| Outra fonte | Usa outra fonte do mesmo título, se houver |
| Canal anterior | Volta ao canal que você via antes |
| Voltar | Fecha o player |
Se um canal não começa, esses botões aparecem depois de cerca de 30 a 50 segundos. O app continua tentando em segundo plano.

=== error-messages | fix | erro,código,401,403,404,410,429,458,509,512,500,503,certificado,formato,com defeito,vpn desconectada,vpn não conectada,gravação interrompida,incompleta,outro aparelho,enviar vazio
# O que significam as mensagens de erro
Encontre o seu número ou texto. A maioria dos erros vem do provedor, não do app.
| Mensagem | Significado | O que fazer |
| 401 / 403 Acesso negado | Login errado ou assinatura vencida | Confira o login, pergunte ao provedor |
| 404 / 410 Não existe mais | O canal ou título foi removido | [Recarregue](playlist-not-loading) a lista |
| 429 / 458 / 509 Máximo de conexões | Muitos aparelhos ao mesmo tempo | Feche os outros aparelhos, espere um minuto |
| Outro dispositivo pode estar usando a conexão – tentando novamente … | O seu login está em uso em outro aparelho | Pare-o lá. O app continua tentando |
| 512 Conexão recusada | Endereço do servidor antigo ou bloqueado | Peça o endereço atual |
| 500 a 599 | O provedor tem um problema | Tente mais tarde |
| Sem conexão com o provedor | A internet ou o servidor estão fora do ar | Confira a internet, o roteador e a VPN |
| O certificado não confere | O endereço não combina com o servidor | Peça o endereço atual |
| Não é possível tocar este formato de vídeo | Pesado demais para este aparelho | Escolha uma qualidade mais baixa, HD em vez de 4K |
| O fluxo está com defeito ou não é compatível | Fluxo quebrado | Tente outra qualidade ou outro canal |
| Pouco espaço livre | A TV está cheia | Apague os apps que não usa |
| Conteúdo grande demais para a memória | Lista grande demais | [Carregue menos idiomas](categories-languages) |
| A lista chegou incompleta. Tente novamente mais tarde. | O provedor enviou só uma parte | [Carregue-a de novo mais tarde](playlist-not-loading) |
| O portal recusou o login. Verifique o endereço e o endereço MAC. | O endereço do portal ou o MAC está errado | Confira os dois e tente [*Enviar vazio*](add-playlist) |
| Gravação interrompida | Armazenamento cheio, limite de 4 GB ou sem conexão | [Veja gravações](rewind-record) |
| VPN não ligada | O kill switch bloqueia a internet do app | [Reconecte a VPN](vpn) |
| VPN desligada | A VPN terminou | [Reconecte a VPN](vpn) |
| O servidor VPN não responde | O servidor VPN está fora do ar ou errado | [Tente outro servidor](vpn) |
## Quem pode resolver?
O app só mostra o que o seu provedor envia. Com 401, 403, 458, 512 e 5xx só o provedor pode ajudar.

=== buffering | fix | travadas,atraso,buffer,congelar,internet lenta,círculo de carregamento,4k,tremor,wifi,canal reserva,canal substituto,leitura antecipada,mudar qualidade,filmes que param
# A imagem trava ou para
Normalmente é a conexão. Teste nesta ordem.
## Teste rápido
1. Tente **outro canal**. Se ele roda bem, o primeiro canal é o problema.
2. Escolha uma **qualidade mais baixa**. O 4K precisa de muita velocidade.
3. Aproxime a TV do roteador ou use um **cabo de rede**.
4. Reinicie o roteador e a TV.
## Configurações que ajudam
| Configuração | Onde |
| Buffer maior | [[Configurações > Player > Rede e taxa de quadros > Buffer (para conexões lentas)]] |
| Tentar por mais tempo depois de uma pausa | [[Configurações > Player > Rede e taxa de quadros > Novas tentativas automáticas]], escolha *Mais* |
| Limitar a qualidade | [[Configurações > Player > Fonte e qualidade]] |
| Mudar de qualidade sozinho | [[Configurações > Player > Fonte e qualidade > TV ao vivo: outra qualidade ao travar]] |
| Carregar filmes com mais antecedência | [[Configurações > Player > Rede e taxa de quadros > Pré-carregamento maior para filmes (beta)]] |
| Aliviar um stick fraco | [[Configurações > Geral > Desempenho do aparelho > Aparelho fraco]] |
A leitura antecipada só funciona com Android 8.1 ou mais novo e mais de 3 GB de memória. Ela cobre falhas curtas. Não ajuda se a sua conexão é sempre lenta demais.
## Escolher o seu próprio canal reserva
Se um canal trava, para ou não começa, o app pode mudar para um canal que você escolher.
1. Segure **OK** no canal e escolha [[Escolher canal reserva]].
2. Segure **OK** no outro canal e escolha *Usar como reserva de “…”*.
3. Ligue [[TV ao vivo: outra qualidade ao travar]], veja a tabela acima.
Você pode escolher até três. O app só volta quando você troca de canal.
## Só à noite?
Então o provedor ou a sua linha de internet estão sobrecarregados. Um buffer maior ajuda um pouco. O resto depende do provedor.
## A imagem treme nos filmes, sem carregar?
Ligue [[Ajustar taxa de quadros]] na mesma página do player.

=== no-sound | fix | som,áudio,mudo,baixo,silêncio,volume,ac3,dts,dolby,soundbar,alto,fora de sincronia,atraso do áudio,som adiantado,som atrasado,o som para
# Sem som, ou o som está muito baixo
Muitas vezes é só uma faixa de áudio errada.
## Nenhum som
? Onde falta o som?
= Só na tela inicial
Isso é o esperado. A pequena prévia da tela inicial fica sempre sem som.
= Em um canal ou filme
Abra [[Áudio e legendas]] no player e escolha **outra faixa de áudio**.
= Em todo o app
1. Confira o volume e o mudo na TV **e** na soundbar.
2. Apertou mudo no controle do celular? Aperte de novo.
3. Coloque [[Configurações > Áudio e legendas > Equalizar o volume]] em *Desligado* para testar.
4. Reinicie a TV.
= Também em outros apps
Então o problema é a TV ou o cabo. Confira a saída de som nas configurações da TV.
## Muito baixo, ou as vozes são difíceis de entender
Abra [[Configurações > Áudio e legendas > Equalizar o volume]] e escolha *Clear speech*. *Night mode* deixa as cenas barulhentas mais suaves.
## O som e a imagem não combinam
Abra [[Configurações]] no player e mude [[Atraso de áudio]]. Vale para todos os títulos neste aparelho.
## O player pausa sozinho
Outro app ou um assistente de voz assumiu o som. Aperte reproduzir para continuar.

=== guide-empty | fix | sem epg,guia vazio,programa errado,horário errado,xmltv,sem informação,fuso horário,guias públicos,xz,gz,diferença de horário,uma hora de diferença,horas deslocadas,configurar guia
# O guia de TV está vazio ou errado
Três causas diferentes, três soluções rápidas.
? O que está errado?
= O guia está vazio para todos os canais
1. Espere alguns minutos depois de carregar a lista.
2. Escolha [[Configurar guia]] no guia vazio, ou abra [[Configurações > TV ao vivo e guia > Guia de programação]], e escolha [[Recarregar]].
3. Ainda vazio? Talvez o seu provedor não envie um guia. Se ele tiver um **endereço XMLTV**, digite-o ali e escolha [[Salvar e carregar]]. Arquivos que terminam em .xml, .gz e .xz funcionam.
4. Sem endereço? Escolha até três países em [[Guias de TV livres]] na mesma página. Essa coleção gratuita preenche canais sem guia. Ela pode sumir a qualquer momento.
= Só alguns canais estão vazios ou mostram outro programa
1. Mantenha **OK** pressionado sobre o canal.
2. Escolha [[Escolher guia de TV …]].
3. Escolha o canal correspondente, mesmo que o nome seja um pouco diferente.
= Todos os horários estão deslocados em horas
1. Confira o [[Fuso horário]] em [[Configurações > Idioma e região]].
2. [[Corrigir automaticamente o fuso do guia]] está ligado em [[Configurações > TV ao vivo e guia > Guia de programação]]? O app compara então o guia com o guia curto do seu provedor e mostra a correção detectada. Ele não muda o seu próprio guia de TV.
= Os horários estão errados só em um canal
1. Segure **OK** no canal e escolha *Desvio horário no guia de TV …*.
2. Escolha a linha com o programa que está mesmo no ar agora.
= Canais de eventos não têm guia
O app pode ler o jogo e o horário no nome do canal. [Como ligar](tv-guide)

=== titles-missing | fix | faltando,não encontrado,busca,canais sumiram,séries,episódios,categorias faltando,desapareceu,ocultos pela sua escolha,carregar tudo,incompleta,filtro do portal,continuar buscando
# Faltam canais, filmes ou séries
Muitas vezes eles só estão filtrados.
## Confira nesta ordem
1. **Idiomas:** abra [[Configurações > Gêneros e categorias > Idiomas do conteúdo]]. O idioma está ligado?
2. **Categorias:** a categoria está oculta em [[Mostrar y ocultar categorías]]?
3. **Controle parental:** [[Ocultar conteúdo adulto]] também pode esconder títulos por engano.
4. **Escolha ao adicionar:** veja a sua lista em [[Configurações > Listas]]. Diz ali que a sua escolha oculta itens? Abra [[Escolher conteúdo]] e escolha [[Carregar tudo]].
5. **Títulos com defeito:** [[Ocultar títulos com falha]] está ligado em [[Configurações > Player > Fonte e qualidade]]?
6. **Atualizar:** escolha [[Recarregar]] em [[Configurações > Listas]].
## Ainda faltam?
Escolha [[Recarregar a lista completa]] em [[Configurações > Listas]]. Seus favoritos e logins ficam.
O app disse que a lista chegou incompleta? [O que fazer então](playlist-not-loading)
## Você usa um portal Stalker
No começo o app carrega só uma parte de cada categoria. Use a **busca**: ela também encontra títulos no portal. A página de busca mostra até onde vai o índice de títulos. Você pode buscar em tudo antes que ele termine.
Um filtro em uma categoria continua buscando sozinho. Se ele perguntar, escolha [[Continuar a procurar]].
## Sua lista sumiu depois de reiniciar
Atualize para a versão mais recente e carregue a lista de novo. Se acontecer de novo, por favor [informe](report-problem).

=== app-slow | fix | lento,travando,lentidão,trava,memória,fire tv stick,congela,armazenamento,cache
# O app está lento ou trava
Sticks pequenos têm pouca memória. Estes passos ajudam mais.
1. Abra [[Configurações > Geral > Desempenho do aparelho]] e escolha [[Aparelho fraco]]. Isso desliga animações e prévias.
2. Carregue [menos idiomas e categorias](categories-languages). Com listas grandes, isso ajuda mais do que qualquer outra coisa.
3. Reinicie a TV: tire da tomada por dez segundos.
4. Libere espaço. Exclua apps que você não usa e esvazie o cache em [[Configurações > Armazenamento > Cache]].
5. [Instale a versão mais recente](update-fails).
! Depois de uma atualização, o app organiza a sua lista uma vez em segundo plano. Deixe aberto por alguns minutos.
Ainda trava? [Envie o relatório](report-problem). Ele mostra o que aconteceu.

=== phone-page | fix | qr,a página não abre,código errado,bloqueado,não conectado,wifi,rede de convidados,código de 6 dígitos,pede o código de novo
# A página do celular não abre
Na maioria dos casos, o celular e a TV não estão na mesma rede.
## Confira isto
1. O celular e a TV usam o **mesmo Wi-Fi**. Não uma rede de convidados, nem dados móveis.
2. **VPN desligada** no celular.
3. O app está **aberto** na TV.
4. Digite à mão o endereço embaixo do código QR, exatamente como mostrado e com *http://*.
| Mensagem | O que fazer |
| Código errado | Leia de novo o código de 6 dígitos na TV. Ele muda quando o app é reiniciado |
| Bloqueado | Muitos códigos errados. Espere um minuto |
| O aparelho não está conectado a um Wi-Fi | Conecte primeiro a TV à sua rede doméstica |
## Ainda nada?
Alguns roteadores separam os aparelhos entre si. Procure *AP isolation* ou *client isolation* no roteador e desligue.

=== update-fails | fix | atualização,instalar,assinatura,play protect,bloqueado,nocivo,fontes desconhecidas,não instalado
# Instale uma atualização, ou conserte uma que falha
Suas listas e favoritos ficam quando você instala por cima da versão antiga.
## Atualizar
1. Abra [[Configurações > Atualizações]].
2. Escolha [[Buscar atualizações agora]] e depois [[Baixar e instalar]].
## Se falhar
? O que a TV diz?
= Não permitido / apps desconhecidos
Permita [[Install unknown apps]] para o **IPVIO Stream** nas configurações da TV. [Onde encontrar](install).
= A assinatura não confere
Sua versão instalada veio de outra fonte. Primeiro [faça um backup](backup-transfer), depois desinstale e instale a [versão oficial](install).
= O Play Protect bloqueia o app
Confira se você baixou o arquivo oficial. Se você confia nele, escolha [[Install anyway]] em *Mais detalhes*. Algumas boxes não oferecem isso. Para elas ainda não temos solução.
= Download incompleto ou checksum errado
Confira o espaço livre e tente de novo. Se falhar outra vez, use o código do Downloader **4200542**.
! Não desinstale o app sem backup. Ao desinstalar, listas, favoritos e gravações são apagados.

=== report-problem | fix | bug,contato,ajuda,suporte,reddit,github,informar,diagnóstico,log
# Informe um problema
Nada ajudou? Então precisamos saber o que a sua TV vê.
## Obter o relatório
1. Abra [[Configurações > Diagnóstico]].
2. Escolha [[Abrir no celular]] e leia o código QR.
3. Copie o texto no celular.
O relatório não contém endereços, nomes de usuário nem senhas.
## Enviar
{report}
Escreva o que você fez, o que aconteceu e qual aparelho usa. **Nunca publique o endereço da sua lista nem o seu login.**

=== privacy | about | privacidade,dados,rastreamento,cookies,segurança,criptografia,trakt,armazenamento,senha,vpn,kill switch,anônimo,iptv-org,epgshare01,jellyfin,webdav,live sync
# Privacidade e segurança
O que o app e este site fazem com os seus dados.
## O app
O IPVIO Stream é gratuito e de código aberto (GPL-3.0). Ele não tem contas próprias nem servidor próprio. O desenvolvedor não recebe os seus dados, e o app não tem análise nem publicidade.
## O que fica no seu aparelho
- Listas e seus dados de login, favoritos, histórico de exibição, configurações e chaves de API ficam salvos somente no seu aparelho.
- Os endereços das listas com seus dados de login são criptografados com o keystore do Android, quando o aparelho tem um. Sem keystore, são salvos sem criptografia.
- Um arquivo de backup só é criado quando você pede. Você escolhe para onde ele vai: um arquivo, o celular ou o seu próprio Google Drive, se você ligar isso. As listas em um backup são criptografadas com a sua senha. Backups feitos antes da versão 1.7 não são criptografados.
- “Continuar assistindo” é salvo e sincronizado sem endereços de stream. Backups feitos com a versão 1.5.8 ou mais antiga ainda os contêm, e com eles o seu login. Apague esses arquivos.
- **Modo anônimo:** enquanto está ligado, o app não guarda histórico, pontos de retomada, marcas de assistido nem buscas. O seu provedor ainda vê o que você reproduz.
## Com o que o app se conecta
- **O seu provedor de listas** recebe as solicitações necessárias para tocar e listar o conteúdo.
- **GitHub**: o app procura atualizações lá.
- **TMDB, OMDb e os serviços de legendas** só são usados com chaves que você digita. Eles recebem os títulos que você pesquisa. O TheIntroDB não precisa de chave.
- **MDBList** (opcional): com uma chave, o app envia IDs de títulos e endereços de listas para api.mdblist.com para obter notas e itens de listas. Sem chave, nada é enviado. A chave é criptografada no aparelho e não faz parte dos backups.
- **Os servidores de backup Xtream** recebem o login da lista deles. Adicione só endereços em que você confia.
- **TMDB, categorias inteligentes e infantil** (opcional): com a sua permissão, o app pede ao TMDB listas gerais de títulos. Para a área e o perfil infantil, ele também pede a classificação por idade de títulos infantis e familiares, pelo número TMDB.
- **iptv-org** (opcional, desligado no começo): logotipos e dados abertos de canais. Esse servidor e os servidores dos logotipos veem o seu endereço IP.
- **epgshare01.online** (opcional, desligado no começo): guias de TV públicos dos países que você escolher. Esse servidor vê o seu endereço IP.
- **Seus próprios servidores** (opcional): o Jellyfin recebe uma vez o seu nome e senha, o modelo do aparelho e a versão do app. Uma pasta de rede recebe as suas gravações e o login que você digitou. Senhas e chaves de acesso não estão em nenhum backup.
- **Google Drive** (opcional): backups e Live sync vão para uma pasta do app no seu próprio Drive. Listas, logins e chaves de API só chegam lá criptografados com a sua senha de sincronização. Nomes de categorias ocultas, listas e perfis, e as configurações, não são criptografados lá.
- **Códigos QR de ajuda:** a TV não envia nada. O link contém o tema, o código de erro, o idioma, a versão do app e o modelo do aparelho.
## Trakt (opcional)
O IPVIO Stream usa o Trakt, mas não é endossado nem certificado pelo Trakt. Ele fica desligado até você conectá-lo em [[Configurações > Importar e Trakt]].
- O app lê os filmes e episódios que você assistiu e a sua lista para ver. Ele **só lê** e nunca muda a sua conta Trakt. Cada perfil tem a sua própria conexão.
- Os títulos são comparados com a sua lista no aparelho. Nada é enviado a outro lugar além do Trakt.
- Você entra em trakt.tv pelo celular. O Trakt então envia o celular para uma [página deste site](https://emrodev.github.io/IPVIO-Stream/trakt-callback/) que só mostra um código de uso único e não guarda nem envia nada.
- O token de acesso e o de atualização são criptografados com o keystore do Android. Sem keystore, nada é guardado e o login é recusado. Os tokens não fazem parte do arquivo de backup.
- [[Desconectar Trakt]] na mesma página revoga o token no Trakt e o apaga do aparelho.
## O que você deve saber
- As páginas do **controle no celular** usam HTTP simples na sua rede local e são protegidas só por um código de 6 dígitos. Use-as só no seu próprio Wi-Fi de confiança. Quem tem o código pode, por exemplo, ver e mudar endereços de listas, que podem conter senhas. Outras pessoas na mesma rede podem ler o que você digita no celular.
- As **conexões sem criptografia** são permitidas no app, porque muitos provedores de IPTV entregam seus fluxos por HTTP simples.
- **Problemas de certificado:** se um certificado não corresponde ao nome do servidor, o app pode passar de HTTPS para HTTP sem aviso. Isso é usado no login Stalker, então os dados de login podem ser enviados sem criptografia.
- **VPN:** o kill switch está desligado no começo. Sem ele, o tráfego continua sem VPN se o túnel cair. Ele cobre só este app, não players externos nem outros apps. [Mais sobre a VPN](vpn)
- **Servidor DNS próprio:** o DNS comum envia sem criptografia os nomes dos sites visitados. Use um endereço https para consultas criptografadas. A configuração não cobre o fluxo de vídeo.
Todos os pontos conhecidos estão nas [notas de segurança](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/SECURITY.md). Esta página é um resumo delas e da [política de privacidade](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/PRIVACY.md).
## Este site
- Sem cookies, sem análise, sem publicidade. Páginas, fontes e imagens vêm todas deste site.
- O **armazenamento local** do navegador guarda uma só coisa: o idioma, se você clicar na troca de idioma.
- O **armazenamento de sessão** guarda a versão do app, o aparelho e o código de erro de um código QR do app, para preencher um relatório de problema. O navegador o apaga quando você fecha a aba.
- A **busca** roda no seu navegador.
- O **relatório de problema** não envia nada sozinho. Se você escolher Reddit ou GitHub, o seu texto faz parte do link que se abre lá.
- O site é hospedado pelo **GitHub Pages**. O GitHub recebe o que qualquer servidor web recebe, como o seu endereço IP e o endereço da página, incluindo o que um código QR do app acrescenta. Veja a [declaração de privacidade do GitHub](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
## Perguntas
Pergunte no [GitHub](https://github.com/Emrodev/IPVIO-Stream/issues). Nunca publique o endereço da sua lista nem o seu login.

=== verify-apk | about | verificar,apk,assinatura,certificado,sha-256,checksum,atestado,genuíno,oficial
# Verifique o APK
Confira se o seu IPVIO-Stream.apk é assinado pelo projeto.
Você precisa de um computador e do arquivo baixado. O arquivo oficial está na [página de versões](https://github.com/Emrodev/IPVIO-Stream/releases/latest).
## Conferir o certificado
Todo APK publicado é assinado com o certificado do projeto. O digest SHA-256 desse certificado é:
```
e447a64b67fa17ad8caf0372e93e8b52fc9809b9e4c17c75e8477538ebe8b560
```
Para conferir um arquivo baixado:
```
apksigner verify --print-certs IPVIO-Stream.apk
```
A linha *certificate SHA-256 digest* deve mostrar o digest acima. O *apksigner* faz parte das build-tools do Android SDK.
! Se o digest for diferente, não instale o arquivo.
## Conferir a compilação (opcional)
As versões compiladas pelo GitHub Actions também trazem um atestado de proveniência, que mostra que o arquivo foi compilado a partir deste repositório pelo fluxo de publicação. Confira com a [CLI do GitHub](https://cli.github.com/):
```
gh attestation verify IPVIO-Stream.apk --repo Emrodev/IPVIO-Stream
```
As versões publicadas antes da inclusão do passo de atestado não têm atestado.
Próximo passo: [instale o app](install).

=== quick-start-tv | start | tv,primeiro início,controle remoto,iniciante,configurar,lista de teste,fire tv,google tv,android tv
# Início rápido na TV
Da instalação ao primeiro canal, passo a passo. Você só precisa da TV e do controle remoto.
! O IPVIO Stream não fornece nenhum conteúdo. Sem um provedor de IPTV não há canais, filmes nem séries. O app é apenas um reprodutor.
Com o celular é mais rápido: leia com ele o código QR da TV e digite lá o endereço. Os demais passos continuam iguais.
## 1. Obtenha o endereço da lista
Seu provedor fornece um endereço web (M3U), ou um servidor, nome de usuário e senha (Xtream). Sem um deles, o app não mostra canais.
Quer apenas testar? Use a lista de teste pública: https://iptv-org.github.io/iptv/index.m3u
É uma lista pública e gratuita de um projeto da comunidade. Ela tem cerca de 11.000 canais da internet, não apenas exemplos. Não somos nós que a mantemos, e muitos canais deixam de funcionar ou mudam. Use-a apenas para experimentar o app.
## 2. Instale o app na TV
O IPVIO Stream funciona em Fire TV, Google TV e Android TV. Veja como instalar: [Instalar o app](install).
## 3. Abra o Add playlist
Abra o IPVIO Stream na TV e escolha [[Adicionar lista]].
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 4. Digite a lista
Escolha [[Digitar aqui]], depois [[Link M3U]] (ou [[Xtream-Login]]). Digite o endereço ou os dados de acesso com o controle remoto. Escolha [[Adicionar]]. Depois a TV mostra uma janela "Choose on the phone" com um código QR. Dá para continuar sem o celular: escolha [[Escolher na TV]] para fechar a janela e seguir.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 5. Escolha os países e carregue os canais
A TV mostra a tela “De quais países você quer assistir?”. No começo tudo está selecionado. Tire os países de que você não precisa e escolha [[Carregar]]. Com [[Escolher categorias avulsas]] você escolhe com mais precisão, com [[Escolher no celular]] você faz isso no celular, e [[Carregar tudo]] pula a pergunta. Menos países carregam mais rápido. Depois espere até a lista de canais aparecer.
{img:quick-countries|The country screen}
## 6. Se nada acontecer
- **"Not found (404) or server not found"**: o endereço está errado, ou a TV não alcança o servidor. Confira o endereço letra por letra. Detalhes: [A lista não carrega](playlist-not-loading).
