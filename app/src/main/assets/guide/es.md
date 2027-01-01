=== install | start | descargar,apk,fire tv,firestick,google tv,android tv,downloader,4200542,vega
# Instalar la app en Fire TV o Android TV
Dos minutos con la app gratuita Downloader. No necesitas cuenta.
## ¿Qué dispositivo tienes?
? Elige tu dispositivo para ver cómo instalarla
= Fire TV
Algunos modelos nuevos de Fire TV usan Vega OS en lugar de Android. Las apps de Android, como esta, no se pueden instalar en ellos.
1. Abre la tienda de aplicaciones de la tele e instala **Downloader** (de AFTVnews).
2. Abre Downloader e introduce el código **4200542**. El archivo de la app se descarga.
3. La tele pide permiso. Permite [[Install unknown apps]] para Downloader.
4. Elige **Install** y después **Open**.
**¿Dónde está el permiso?** Abre [[Settings > My Fire TV > Developer options > Install unknown apps]] y activa Downloader. Si no ves *Developer options*, abre [[My Fire TV > About]] y pulsa OK siete veces sobre el nombre de tu dispositivo.
= Google TV, Android TV o caja Android
1. Abre la tienda de aplicaciones de la tele e instala **Downloader** (de AFTVnews).
2. Abre Downloader e introduce el código **4200542**. El archivo de la app se descarga.
3. La tele pide permiso. Permite [[Install unknown apps]] para Downloader.
4. Elige **Install** y después **Open**.
**¿Dónde está el permiso?** Abre los ajustes de la tele y busca [[Apps > Security & restrictions > Unknown sources]]. Activa Downloader. Los nombres cambian un poco según la marca.
= Teléfono o tablet Android
Descarga el archivo desde la [página de versiones](https://github.com/Emrodev/IPVIO-Stream/releases/latest) en el navegador, ábrelo y permite la instalación.
= Fire TV con Vega OS
**IPVIO no funciona aquí.** Vega OS no es Android. Las apps de Android, como esta, no se pueden instalar en él.
= TV Samsung (Tizen) o TV LG (webOS)
**IPVIO no funciona aquí.** No hay versión para Samsung Tizen ni para LG webOS.
= Apple TV
**IPVIO no funciona aquí.** No hay versión para Apple TV.
! Necesitas Android 7.0 o posterior.
¿Quieres estar seguro del archivo? [Verifica el APK](verify-apk).
Siguiente paso: [añade tu lista](add-playlist).

=== add-playlist | start | m3u,xtream,stalker,mac,login,link,url,portal,demo,añadir lista,qué enlace,user agent,identificador,número de serie,device id,países,ordenar lista,drm,clearkey,widevine,incompleta
# Añade tu lista
IPVIO es solo un reproductor. Los canales vienen de tu propia lista.
! La app no incluye canales, películas ni series, y no podemos darte un enlace. El acceso te lo da tu proveedor de IPTV.
## ¿Qué te dio tu proveedor?
? Elige lo que tienes
= Una dirección web (M3U)
1. Elige [[Escribir aquí]] y luego [[Enlace M3U]].
2. Escribe la dirección completa, con *http://* o *https://*.
3. Elige [[Añadir]].
= Servidor, nombre de usuario y contraseña (Xtream)
1. Elige [[Escribir aquí]] y luego [[Xtream-Login]].
2. Introduce el servidor, el nombre de usuario y la contraseña. Las mayúsculas importan.
3. Elige [[Añadir]].
= Dirección del portal y dirección MAC (Stalker)
1. Elige [[Escribir aquí]] y luego [[Portal Stalker]].
2. Introduce la dirección del portal y la dirección MAC, por ejemplo *00:1A:79:12:34:56*.
3. Elige [[Añadir]].
¿El portal rechaza el acceso? Abre [[Avanzado]] y cambia *Campos vacíos: Automático* por *Campos vacíos: Enviar vacío*. Hazlo solo si tu proveedor lo exige o si no puedes entrar de otra forma.
= Un archivo
Elige [[Escribir aquí]] y luego [[Archivo del dispositivo]]. Si tu tele no tiene selector de archivos, [envía el archivo desde el móvil](phone-setup).
= Todavía nada
Elige [[Continuar sin lista]]. Se abre una demo con canales de muestra para que lo mires antes. No se guarda nada.
{img:add-playlist|La pantalla Añadir lista}
## ¿Escribir es muy lento?
Escanea el código QR junto al formulario y [escribe desde tu móvil](phone-setup). Es la forma más fácil.
## Elige solo lo que necesitas
La app pregunta qué países y categorías debe cargar. Al principio está todo seleccionado: quita lo que no quieras. Así la app arranca más rápido y necesita menos memoria. Puedes cambiarlo después en [[Ajustes > Listas > Elegir contenido]].
## Casos especiales
- **Tu proveedor solo acepta una app concreta:** abre [[Avanzado]] y cambia el identificador a *Identificador: propio*. Más tarde lo encuentras en [[Ajustes > Listas > Editar]].
- **Canales protegidos:** los canales con ClearKey funcionan. Widevine y PlayReady no. Esos flujos no se pueden descargar.
- **Demasiado en la lista:** [[Ajustes > Listas > Ordenar la lista]] te ayuda a ordenarla. [Cómo funciona](categories-languages)
- **Tu propio servidor en casa:** [Jellyfin y Tvheadend](own-servers)
¿No carga? Ve a [La lista no se carga](playlist-not-loading).
[Sácale todo el partido a IPVIO](best-setup)

=== best-setup | start | mejores ajustes,consejos,trucos,recomendado,primeros pasos,configurar,optimizar,personalizar,blog,cómo usar,perfil infantil,lista de pasos
# Sácale todo el partido a IPVIO
Configura la app una vez, en el orden correcto, y parecerá hecha para ti.
! IPVIO Stream no ofrece contenido. Sin un proveedor de IPTV no hay canales, películas ni series. La app es solo un reproductor.
No tienes que hacerlo todo. Quédate con lo que te guste y sáltate el resto. ¿Poco tiempo? Los pasos 1 a 3 son los que más se notan.
## 1. Añade tu lista y quédate solo con lo que ves
Sin lista no hay nada que ver, así que [añádela primero](add-playlist). Después, ordena enseguida. ¿Qué idiomas hablas? ¿Qué categorías no abrirás nunca? Todo lo que dejas fuera hace la app más rápida y clara.
- ¿Has cambiado de idea? Vuelve a elegir con [[Listas > Elegir contenido]] en los ajustes.
- Oculta categorías sueltas en [[Ajustes > Géneros y categorías > Mostrar y ocultar categorías]], o deja que [[Ajustes > Listas > Ordenar la lista]] te ayude.
- Decide cada cuánto se actualiza la lista en [[Ajustes > Listas > Actualizar automáticamente]]. Una vez al día es un buen comienzo.
## 2. Usa el móvil, no el mando
Ordenar, escribir y elegir favoritos es mucho más rápido en el móvil. Abre [[Búsqueda con el móvil]] al final del menú y escanea el código QR. No necesitas ninguna app. [Cómo conectar el móvil](phone-setup)
{img:shots/29-phone-setup-s|Configuración en el móvil: listas, categorías, equipos favoritos y claves API}
## 3. ¿Te gustan las películas y series? Introduce las claves API
Las claves son gratuitas y traen pósteres, descripciones, valoraciones y subtítulos. Muchos de los extras de abajo necesitan la clave de TMDB. Introdúcelas en el móvil en [[Configuración > Claves API]] o en la tele en [[Ajustes > Claves API]].
| Clave | Qué obtienes |
| TMDB | Pósteres, descripciones, reparto, tráilers, Discover y categorías inteligentes |
| OMDb | Valoraciones de IMDb y Rotten Tomatoes |
| OpenSubtitles, SubDL | [Subtítulos para descargar](find-subtitles) |
| MDBList | Más valoraciones, por ejemplo de Metacritic y Letterboxd |
Después reinicia la app una vez. [Dónde conseguir las claves](posters-ratings)
## 4. Películas y series a tu gusto
- **Discover:** dile tu estado de ánimo y tu tiempo, y te propone títulos de tu propia lista. Ideal para encontrar películas que no sabías que tenías. Actívalo en [[Ajustes > Discover]].
- **Categorías inteligentes:** atracos, cárcel, viajes en el tiempo, slashers y muchas más que no existen en los géneros normales. Están en [[Ajustes > Géneros y categorías > Categorías inteligentes]].
- **Títulos limpios:** [[Ajustes > Géneros y categorías > Limpiar títulos]] oculta prefijos como *DE |* delante de los nombres.
- **¿Te gusta el anime?** Activa la [[Sección de anime]]. Tendrá su propia entrada en el menú. El interruptor está en la página de categorías inteligentes.
- **¿Hay niños en casa?** La [[Sección infantil]], en la misma página, muestra solo títulos infantiles y familiares hasta la edad que elijas.
- **Tus listas:** trae tu watchlist de Letterboxd o tu MyAnimeList, o conecta Trakt, en [[Ajustes > Importar y Trakt]].
- **Directo a las categorías:** ¿no necesitas las páginas de inicio de Películas y Series? Activa [[Películas y series directamente a las categorías]] en [[Ajustes > General > Al iniciar]].
{img:shots/13-discover-suggestion-s|Discover propone un título de tu lista}
! La sección infantil no es un bloqueo. El resto de la app sigue abierto. Para una zona cerrada, añade un [perfil infantil](profiles-parental).
**¿La reproducción se para todo el rato?** Usa el botón de descarga en la página de una película o un episodio y míralo después sin pausas de carga. Descarga solo lo que tengas permitido y consulta las condiciones de tu proveedor.
## 5. Ordena la TV en directo
1. En el móvil, abre [[Configuración > Categorías de Live TV]]. Sube tus categorías y oculta las demás.
2. Busca tus canales en el móvil y toca la estrella. Ya están en tus [favoritos](favorites). En la tele, mantén pulsado **OK** sobre el canal.
3. ¿No necesitas las categorías propias de la app para deportes, películas, documentales, niños, noticias y música? Desactiva [[Categorías de género en Live TV]] en [[Ajustes > TV en directo y guía > Canales]].
4. En la misma página, [[Agrupar calidades de canales]] decide si HD, FHD y 4K de un canal comparten una sola fila.
5. ¿Tienes una dirección XMLTV propia? Introdúcela en [[Ajustes > TV en directo y guía > Guía de TV]]. Rellena los huecos de la guía de TV.
6. Elige qué botones del reproductor quieres ver, y en qué orden, en [[Ajustes > TV en directo y guía > Control]].
{img:shots/03-live-list-s|La lista de canales en la TV en directo}
## 6. Crea tu propio Sports Hub
Partidos en directo, calendario, ligas y clasificaciones en un solo lugar. Es mucho mejor cuando solo muestra tu deporte.
1. En [[Ajustes > Sports Hub > Deportes]], desactiva todos los deportes que no ves. [[Competiciones]] hace lo mismo con ligas y copas sueltas.
2. Abre el Sports Hub, ve a tu equipo y elige [[Añadir a favoritos]]. En el móvil está en [[Configuración > Equipos favoritos]].
3. Haz lo mismo con tus ligas favoritas.
4. Con [[Personalizar Sports Hub]] ordenas las pestañas o las ocultas. [Todo sobre el Sports Hub](sports-hub)
{img:shots/34-sports-favorites-s|Tus equipos y ligas en el Sports Hub}
¿No ves nada de deporte? Oculta el Sports Hub en el menú, mira el paso 8.
## 7. Ajusta el sonido y los subtítulos una sola vez
Todo esto está en [[Ajustes > Audio y subtítulos]].
- Elige tu idioma en [[Pista de audio]]. La app lo escogerá sola.
- ¿Prefieres la versión original? Activa [[Primero el idioma original]].
- ¿Quieres siempre subtítulos? Pon [[Subtítulos]] en [[Siempre activados]] y elige el idioma.
- Elige tamaño, color y fondo en [[Estilo de subtítulos]]. Ves el resultado al momento.
## 8. Déjala bonita
Ves la app todos los días, así que elige algo que te guste.
- **Colores y estilo:** [[Ajustes > Diseño y color]]. Los [[Diseños listos]] cambian todo el aspecto de una vez.
- **Menú:** oculta lo que nunca usas y ordena el resto en [[Ajustes > Menú]].
- **Pantalla de inicio:** elige tus filas en [[Ajustes > Personalizar inicio]].
{img:shots/24-design-colour-s|Diseño y color con vista previa en directo}
## 9. Algunos ajustes que merecen la pena
- **Tráileres:** en las instalaciones nuevas están desactivados. Actívalos para la pantalla de inicio o para la página de una película o serie en [[Ajustes > General > Tráiler]].
- **Sin salvapantallas:** [[Mantener la pantalla encendida al navegar]], en [[Ajustes > General > Control]], mantiene la tele despierta mientras la app está abierta. Práctico si sales un momento de la habitación. Normalmente ya está activado.
- **DNS y VPN:** puedes poner tu propio servidor DNS o [usar una VPN](vpn) en [[Ajustes > General > DNS & VPN]]. La mayoría no lo necesita.
## 10. ¿Varias teles? Mantenlas iguales
Conecta Google Drive en [[Ajustes > Copia de seguridad > Google Drive]] y activa *Live sync* en cada dispositivo. Los favoritos y el historial serán iguales en todas partes. [Cómo configurar Google Drive](google-drive)
Eso es todo. ¡Que lo disfrutes!

=== phone-setup | start | móvil,teléfono,código qr,mando,teclado,escribir,escanear,código de 4 dígitos,smartphone,buscar,código de 6 dígitos,escribir con el móvil,pegar,dictar,botones de colores
# Usa el móvil para escribir, buscar y controlar
Escanea un código QR y tu móvil se convierte en teclado y mando. No necesitas ninguna app en el móvil.
## Conectar
1. Asegúrate de que el móvil y la tele están en la **misma Wi-Fi**.
2. En la tele, abre [[Búsqueda con el móvil]] al final del menú. En una tele nueva, usa el código QR de la pantalla *Añadir lista*.
3. Escanea el código QR con la cámara del móvil.
4. Introduce el **código de 6 dígitos** que aparece en la tele. El móvil lo recuerda hasta que se reinicia la app de la tele.
{img:phone-remote|El mando en el móvil}
## Qué puedes hacer allí
- **Mando:** flechas, OK, volumen, canales, pausa y saltos. Mientras se reproduce algo también puedes cambiar el audio y los subtítulos o buscar subtítulos en línea.
- **Búsqueda:** encuentra una película, una serie o un canal y ponlo en la tele.
- **Configuración:** añade, edita y elimina listas, ordena y oculta categorías, introduce claves de API, asigna los botones de colores y cambia el idioma.
## Escribir en la tele con el teclado del móvil
1. Conecta el móvil una vez, como arriba.
2. En la tele, ve a un campo de texto, por ejemplo la búsqueda.
3. El móvil muestra *Escribir con el móvil*. Escribe, pega o dicta, y elige *Listo*.
Las contraseñas, claves y direcciones que ya están en la tele nunca se muestran en el móvil. Lo que escribes las sustituye. Un PIN solo se introduce con el mando de la tele.
## Enviar una lista desde el móvil
Deja abierta la página del móvil después de enviar la lista. Cuando la tele pregunte por el contenido, lo eliges allí mismo.
! La conexión se queda dentro de tu red doméstica y no está cifrada. No la uses en una Wi-Fi pública.
¿No se abre la página? Ve a [La página del móvil no se abre](phone-page).

=== remote-keys | start | mando,botones,teclas,pulsación larga,mantener ok,menú,cambiar canal,atajo,números,botones de colores,botón rojo,verde,amarillo,azul,asignar,personalizar botones,restablecer botones
# Qué hacen los botones del mando
El truco más útil: mantén pulsado OK. Abre un menú casi en todas partes.
{remote}
## El truco: mantener OK
Mantén pulsado **OK** medio segundo sobre un canal, una película, una categoría o una lista. Se abre un menú con *Añadir a favoritos*, *Subir* y más. Si tu mando tiene **botón de menú**, también sirve.
## Mientras ves la TV en directo
| Botón | Qué pasa |
| Arriba / Abajo | Canal anterior o siguiente |
| Izquierda | Lista de canales |
| Derecha | Guía de TV |
| OK | Mostrar los controles |
| Mantener OK o pulsar 0 | Volver al último canal |
| Números | Ir a ese número de canal |
| Rojo, verde, amarillo, azul | Al principio nada. Tú eliges la función |
## Mientras ves una película
| Botón | Qué pasa |
| Izquierda / Derecha | Retroceder o avanzar |
| OK | Pausa y seguir |
| Arriba / Abajo | Mostrar los controles |
| 0 a 9 | Saltar al 0 % al 90 % |
¿Arriba y Abajo te van al revés? Cámbialo en [[Ajustes > TV en directo y guía > Control]].
## Da tu propia función a los botones
Los botones de colores, OK mantenido, las flechas mantenidas en el reproductor de TV en directo y botones como Info, Guía y Menú pueden hacer lo que tú quieras.
1. Abre [[Ajustes > General > Mando]].
2. Elige un botón, luego [[Pulsar]] o [[Mantener]], y después la función. Por ejemplo *Último canal*, *Modo incógnito sí/no* o *Información técnica (fija)*.
3. ¿Falta tu botón? Elige [[Añadir tecla]] y púlsalo. Si no pasa nada, el dispositivo se queda ese botón para él.
También puedes asignar los botones de colores [en el móvil](phone-setup), en *Configuración*, *Teclas de colores*. Solo allí puedes elegir un canal o una categoría concretos.
¿Mantener pulsado no funciona con tu mando? Pulsa el botón dos veces seguidas. Cuenta como mantener.
! ¿Algo ha dejado de funcionar? Mantén **Atrás** 5 segundos en el reproductor. Todos los botones, menos los de colores, vuelven a la normalidad.
Ningún botón graba. Para grabar, usa el [botón de grabar del reproductor](rewind-record).

=== favorites | watch | favorito,favoritos,corazón,lista de canales,lista propia,ordenar,orden,mover
# Guarda favoritos y crea tus propias listas de canales
Mantén OK sobre un canal. Todo empieza ahí.
## Añadir un canal a favoritos
1. Ve al canal en **TV en directo**.
2. Mantén pulsado **OK**.
3. Elige [[Añadir a favoritos]].
Para una película o una serie, ábrela y elige [[Añadir a favoritos]] en su página.
{img:hold-ok-menu|El menú tras mantener OK sobre un canal}
## Ordenar tus favoritos
Mantén **OK** sobre un favorito y elige [[Subir]] o [[Bajar]]. Los botones de canal arriba y abajo del mando siguen este orden.
## Crear tu propia lista
1. Mantén **OK** sobre un canal y elige [[Nueva lista de canales …]].
2. Pon un nombre a la lista, por ejemplo *Niños* o *Noticias*.
3. En otros canales, vuelve a mantener **OK** y añádelos a la lista.
## ¿Favoritos o Mi lista?
Los **favoritos** (corazón) son lo que te gusta, también canales. **Mi lista** (marcador) es para películas y series que quieres ver más tarde.

=== tv-guide | watch | epg,guía,programación,horario,qué hay,recordatorio,ver lo perdido,archivo,recordatorio automático,avísame,grabar después,evento,pago por visión,ppv
# Abrir y usar la guía de TV
Mira lo que se emite ahora y después, pon recordatorios y ve programas pasados.
## Abrir la guía
Mientras se reproduce un canal, pulsa **Derecha**.
¿No aparece en el menú? Al principio está oculta. Muéstrala en [[Ajustes > Menú]].
{img:tv-guide|La guía de TV}
## En la guía
- **Izquierda / Derecha:** programas anteriores y posteriores
- **Arriba / Abajo:** canales
- **OK en un programa en emisión:** verlo
- **OK en un programa futuro:** poner un recordatorio
- **Mantener OK sobre un programa posterior:** [grabarlo](rewind-record) o recordarlo siempre
- **OK en un programa pasado:** verlo desde el archivo, si el canal lo tiene
## Recordatorios automáticos
La app puede recordarte por sí sola un programa, un equipo o una liga.
1. En la guía de TV, mantén **OK** sobre un programa y elige [[Recordar automáticamente …]].
2. O escribe nombres en [[Ajustes > TV en directo y guía > Recordatorios]].
La app solo busca mientras está abierta, y solo en la guía de TV cargada.
## Canales de eventos sin guía
Algunos canales llevan el partido y la hora en el nombre. Activa [[Horarios de eventos desde el nombre del canal]] en [[Ajustes > TV en directo y guía > Canales]]. El evento aparece entonces como un programa, y la TV en directo recibe la categoría *Eventos por hora*.
! Tu proveedor decide qué canales tienen archivo y cuántos días atrás llega.
¿La guía está vacía o es incorrecta? Ve a [La guía de TV está vacía o es incorrecta](guide-empty).

=== rewind-record | watch | grabar,grabación,pausa,rebobinar,timeshift,búfer,usb,botón rojo,programar grabación,temporizador,tiempo de retroceso,horas,fat32,4 gb,nas,webdav,grabación interrumpida
# Pausar, rebobinar y grabar la TV en directo
Para la TV en directo, vuelve atrás o guarda un programa para más tarde.
## Pausar y rebobinar
1. Abre [[Ajustes > TV en directo y guía > Retroceder y grabar]].
2. Activa [[Retroceder la TV en directo]]. En [[Tiempo de retroceso]] elige de 30 minutos a 4 horas, o deja *Según el tamaño del búfer* y elige un [[Tamaño del búfer]]. 512 MB bastan para unos 10 a 20 minutos en HD.
3. Ahora puedes pausar un canal en directo y volver atrás con las teclas de rebobinado.
4. [[Volver al directo]] te lleva de nuevo al presente.
5. Para saltar lejos, muestra los controles y sube a la barra con **Arriba**. Mantén Izquierda o Derecha y pulsa OK. En el móvil, toca o arrastra la barra.
Una hora necesita unos 2 a 7 GB. Si falta espacio, puedes retroceder menos. Si tienes una memoria USB o una tarjeta SD, elígela en [[Ubicación del búfer]].
! Funciona con emisiones en directo normales, no con HLS. El búfer se borra al cambiar de canal, al cerrar el reproductor o al salir de la app durante 5 minutos. Las grabaciones continúan.
## Grabar
1. Mientras se reproduce un canal, pulsa **OK** y elige el botón redondo [[Grabar]]. El botón rojo del mando no graba.
2. El programa se graba hasta su final, según la guía de TV.
3. Lo encontrarás en [[TV en directo > Grabaciones]].
Elige una memoria USB en [[Ubicación de las grabaciones]], en los mismos ajustes.
! Grabar un canal mientras ves otro necesita una segunda conexión de tu proveedor. Las grabaciones en la carpeta de la app se borran al desinstalarla.
## Programar una grabación
1. En la guía de TV, mantén **OK** sobre un programa posterior y elige [[Grabar]].
2. Si quieres, añade minutos antes y después del programa.
3. Todas las grabaciones programadas están en [[Ajustes > TV en directo y guía > Retroceder y grabar]].
Deja el dispositivo encendido y la app abierta. No hemos probado si un dispositivo también graba en reposo o con la app cerrada. Todavía no puedes programar una serie entera.
## Copiar grabaciones
En la misma página puedes copiar las grabaciones terminadas a Google Drive o a una [carpeta de red en casa](own-servers). La grabación del dispositivo se queda. Durante la copia a Google Drive se muestra una notificación. Android 15 limita cuánto puede durar una copia.
## Una grabación se corta o no empieza
| Mensaje | Qué hacer |
| Almacenamiento casi lleno | Libera espacio o elige otro lugar |
| El archivo llegó al límite de 4 GB (FAT32) | La memoria o tarjeta tiene formato FAT32. Usa el almacenamiento interno o una memoria con otro formato |
| No se puede grabar: quedan menos de 300 MB libres en el lugar de almacenamiento | Borra grabaciones antiguas o usa otra memoria |
| no se guardó por completo (¿se cerró la app o el dispositivo?) | Deja el dispositivo encendido mientras graba |

=== audio-subtitles | watch | idioma,pista de audio,doblaje,original,subtítulos,cc,tamaño de letra,estilo,varios idiomas,idioma original,retraso,desincronizado
# Cambiar el idioma y los subtítulos
Solo para esta película, o como predeterminado para todo.
## Mientras ves
1. Muestra los controles: pulsa **Arriba** o **Abajo** en una película, u **OK** en la TV en directo.
2. Abre [[Audio y subtítulos]].
3. Elige la pista de audio y los subtítulos. La app recuerda tu elección para este título.
{img:audio-subtitles|Audio y subtítulos en el reproductor}
## Define tu predeterminado
Abre [[Ajustes > Audio y subtítulos]]. Elige tu pista de audio preferida, una segunda opción y el idioma de los subtítulos. El tamaño, el color y el fondo de los subtítulos también están ahí.
¿Prefieres el original? Activa [[Primero el idioma original]]. Las películas empiezan entonces en su idioma original, si tu proveedor lo tiene.
## Un título en varios idiomas
En su página, [[Reproducir]] inicia el idioma que mejor te va. Con [[Idioma]] eliges otro. En una serie, mantén **OK** en esa lista para elegir un idioma sin reproducir. *Automático* deshace la elección.
## El sonido o los subtítulos llegan antes o después
Abre [[Ajustes]] en el reproductor y cambia [[Retraso de audio]] o [[Retraso de subtítulos]]. En los canales en directo, la app corrige sola los subtítulos con la hora equivocada.
## ¿Falta tu idioma?
La emisión solo ofrece lo que tu proveedor ha incluido. Si no hay subtítulos, puedes [buscarlos en línea](find-subtitles).

=== find-subtitles | watch | subdl,opensubtitles,búsqueda de subtítulos,sin clave,descargar subtítulos,límite diario,cambiar término de búsqueda,episodio equivocado,borrar clave
# Buscar subtítulos en línea
El reproductor puede buscar subtítulos en internet. Necesitas una clave gratuita, una sola vez.
## Configúralo una vez
1. Crea una cuenta gratuita en **subdl.com** y copia tu **clave de API** desde la página de tu cuenta.
2. En la tele, abre [[Ajustes > Claves API > Subtítulos]] e introdúcela en *SubDL*. La clave es larga, así que [usa el móvil](phone-setup).
3. Pulsa [[Guardar y comprobar]]. Un *Clave válida* en verde significa que funciona.
## Buscar
1. Mientras se reproduce la película, abre [[Audio y subtítulos]].
2. Elige [[Buscar subtítulos en línea]].
3. Elige un resultado. La próxima vez, la app lo carga sola.
¿Resultados equivocados? Cambia el término de búsqueda encima de la lista, por ejemplo por otro nombre o por *S02E05*. También puedes buscar en el [mando del móvil](phone-setup).
## Si no funciona
| Mensaje | Qué hacer |
| No hay clave para la búsqueda de subtítulos | Introduce una clave como se explica arriba |
| Límite diario alcanzado | Espera a mañana o usa SubDL |
| Sin resultados | El servicio no tiene subtítulos para este título o idioma |
OpenSubtitles también funciona, pero su acceso gratuito es muy limitado.

=== sports-hub | watch | deportes,fútbol,partidos,resultados,marcador,en directo,clasificación,liga,equipo,aviso de gol,inicio,eliminatorias,multipartido,filtro,ocultar resultados,spoiler
# Sports Hub: partidos, resultados y tus canales
Mira qué partido se juega ahora, en cuál de tus canales, y ábrelo con una pulsación.
! Los resultados y calendarios vienen de datos públicos, sobre todo de ESPN. Pueden llegar tarde o faltar. Los partidos que puedes ver dependen de tu lista.
## Prepararlo
1. En [[Ajustes > Sports Hub > Deportes]], desactiva los deportes que no ves. [[Competiciones]] hace lo mismo con ligas y copas. Muchas de las pequeñas están desactivadas al principio, por ejemplo boxeo, dardos, rugby y MotoGP.
2. Abre el Sports Hub y añade tus equipos y ligas como favoritos.
3. Elige [[Personalizar Sports Hub]]. En [[Plantillas]] lo preparas todo en un paso, por ejemplo [[En directo primero]] o [[Mis equipos]].
¿Te gustaba más el hub anterior? Elige [[Clásica]] en [[Ajustes > Sports Hub > Vista del Sports Hub]].
## Ver un partido
- **OK sobre un partido:** abre su página con acciones, estadísticas y clasificación. [[Ver en directo]] inicia el canal.
- **Varios canales:** los canales en tus idiomas van primero. La app usa tus idiomas de audio y el idioma de la app.
- **¿Canal equivocado o ninguno?** Abre el partido y elige [[Asignar canal]].
- **Varios partidos a la vez:** en la pestaña *En directo* elige [[Conferencia]]. Cada partido necesita su propia conexión de tu proveedor.
- **Otros partidos mientras ves la tele:** abre *Partidos en juego* en el menú del reproductor de TV en directo. OK cambia a ese partido.
## Mostrar solo lo que puedes ver
Abre el botón de filtro en la parte de arriba del hub.
- [[En mis canales]] muestra solo partidos que emite uno de tus canales.
- [[En mis idiomas]] muestra solo partidos en un canal en tus idiomas.
- [[Guardar este filtro]] guarda tu selección con un nombre. Una pulsación la recupera. Mantén **OK** sobre ella para cambiarle el nombre o borrarla.
¿La lista está vacía? Elige [[Restablecer filtros]]. La app lee el idioma en los nombres de tu proveedor, así que puede faltar o ser incorrecto.
## Encontrar un equipo o mirar más adelante
- **Búsqueda:** la lupa de arriba encuentra equipos, competiciones, partidos y programas deportivos.
- **Toda la semana:** en la pestaña *Calendario* cambia [[Día]] por [[Semana]].
- **Partidos de copa:** la página de una copa o torneo tiene la pestaña [[Eliminatorias]] en cuanto empieza esa fase.
- **Partidos igualados:** [[Emoción ahora]] en el resumen muestra partidos igualados poco antes del final, por ahora solo NBA, NHL y fútbol americano universitario.
## Recordatorios y avisos de gol
1. Activa [[Resultados en directo]] en [[Ajustes > Sports Hub]]. Sin eso no hay avisos.
2. En [[Avisos]] elige de qué quieres enterarte. [[Recordarme]] fija con cuánta antelación: 5, 10, 15 o 30 minutos antes del inicio.
3. La competición debe estar activada. La liga propia de un equipo favorito cuenta siempre.
Los partidos y programas marcados también te avisan con la app cerrada. El dispositivo debe estar encendido y la app necesita permiso para notificaciones.
¿Los avisos llegan antes que el gol en tu pantalla? Sube [[Retraso]] en la misma página.
## Sin spoilers
Activa [[Ocultar resultados]] en [[Ajustes > Sports Hub > Pestañas del Sports Hub]]. También vale para la página de un partido terminado y para el mando del móvil. [[Mostrar resultado]] muestra un solo partido. Los titulares de las noticias aún pueden revelar resultados.
## Si falta algo
? ¿Qué falla?
= No hay partidos o resultados
1. ¿Está activado [[Resultados en directo]] en [[Ajustes > Sports Hub]]?
2. ¿Está activada la competición en [[Competiciones]]?
3. Algunas competiciones pequeñas no tienen minuto en directo y cargan despacio.
= No hay canal para un partido
La app compara el partido con tu guía de TV y los nombres de los canales. ¿Tu [guía de TV está vacía](guide-empty)? Entonces encuentra menos. Siempre puedes usar [[Asignar canal]].
= Falta «Emoción ahora»
Solo aparece mientras hay un partido igualado, y nunca con [[Ocultar resultados]] activado.

=== live-tv | watch | tv en directo,lista de canales,buscar canal,canales nuevos,calidad,hd,4k,logo,imagen en imagen,vista múltiple,vistos recientemente,botones del reproductor,incógnito,pantalla negra
# Saca más partido a la TV en directo
Encuentra canales más rápido y coloca el reproductor a tu gusto.
## Encontrar un canal
- **Buscar en la lista:** elige [[Buscar canales]] encima de la lista de canales. También valen varias palabras, por ejemplo *4K UK*. [[Cerrar]] muestra otra vez la lista completa.
- **Solo categorías o solo con archivo:** usa [[Solo categorías]] y [[Solo catch-up]] encima del campo de texto.
- **Canales nuevos:** la categoría [[Nuevo]] muestra lo que tu proveedor añadió en los últimos 7 días. Solo aparece si hay algo nuevo.
## Calidades de un canal
[[Agrupar calidades de canales]] junta HD, FHD y 4K de un canal en una fila. Mantén **OK** sobre el canal para elegir otra calidad. Con [[Calidades de todas las categorías]] el menú también muestra las de otras categorías. Ambos están en [[Ajustes > TV en directo y guía > Canales]].
## Logos y géneros
En la misma página:
- [[Añadir logos de canales]] añade los logos que faltan. Para un solo canal, mantén **OK** sobre él y elige [[Logo propio]].
- [[Usar datos abiertos de canales]] clasifica más canales en los géneros y reconoce más canales para adultos.
Ambos están desactivados al principio y cargan listas del proyecto libre iptv-org.
## Colocar el reproductor
- **Botones:** abre [[Ajustes]] en el reproductor y elige [[Ordenar botones]]. OK coge un botón, Izquierda y Derecha lo mueven, Arriba lo oculta.
- **Posición:** [[Posición de los botones]] en [[Ajustes > TV en directo y guía > Control]] lleva los botones a la izquierda, al centro o a la derecha.
- **Vistos recientemente:** oculta la fila con [[Mostrar «Visto recientemente»]] en la misma página.
- **¿Pantalla negra entre canales?** Deja activado [[Mantener la última imagen al cambiar de canal]] en [[Ajustes > Reproductor > Fuente y calidad]].
## Ver otra cosa al mismo tiempo
- **Ventana pequeña sobre otras apps:** abre [[Ajustes]] en el reproductor y elige [[Imagen en imagen de Android]]. O activa [[Imagen en imagen al pulsar Inicio]] en [[Ajustes > Reproductor > Fuente y calidad]]. No todos los dispositivos lo tienen.
- **Varios canales:** elige [[Vista múltiple]] en la TV en directo. Cada canal necesita su propia conexión.
## Sin dejar rastro
El [[Modo incógnito]] está en el menú del reproductor y en [[Ajustes > Almacenamiento > Historial]]. Mientras está activado, la app no recuerda nada de lo que ves o buscas. Termina al cerrar la app.

=== movies-series | watch | películas,series,episodios,tráiler,descargar,siguiente episodio,seguir viendo,temporadas,discover,sin conexión,spoiler
# Películas y series: episodios, tráileres y descargas
Pequeños ajustes para una noche larga.
## Series
- **Siguiente episodio:** empieza solo. Tras tres episodios sin pulsar ningún botón, la app pregunta [[¿Sigues viendo?]]. Desactívalo con [[Preguntar tras tres episodios]] en [[Ajustes > Reproductor > Intro y siguiente episodio]].
- **Sin espera entre episodios:** [[Precargar el siguiente episodio]] en la misma página está activado al principio. No funciona con portales Stalker.
- **Disposición:** elige [[Dos columnas]], [[Clásica]] o *TIVIM8* en [[Ajustes > Vista > Página de la serie]].
- **Sin spoilers:** [[Ocultar imágenes de episodios]] en la página de la serie tapa las imágenes.
## Seguir viendo
Mantén **OK** sobre un título para quitarlo de la fila. [[Deshacer]] lo recupera durante unos segundos.
## Tráileres
En las instalaciones nuevas no empieza ningún tráiler solo. Actívalo en [[Ajustes > General > Tráiler]]. En la pantalla de inicio también puedes mantener **OK** sobre un título y elegir [[Tráiler]]. Sin clave de TMDB solo hay tráileres si tu proveedor Xtream los envía.
## Descargas
1. Abre la película o serie y elige [[Descargar]].
2. La encuentras en el menú, en [[Descargas]]. Se reproduce sin internet.
3. En [[Ajustes > Descargas]] eliges el lugar, solo con Wi-Fi, y [[Borrar automáticamente]] tras 14, 30 o 90 días.
Cada perfil tiene sus propias descargas. Los flujos protegidos no se pueden descargar. Descarga solo lo que tengas permitido.
## Encontrar algo nuevo
- **Discover** propone títulos de tu lista. Con [[Me gusta]] y [[No me gusta]] aprende tus gustos. Necesitas una [clave de TMDB](posters-ratings).
- **Detalles al explorar:** en la tele, la cuadrícula muestra encima de los pósteres el año, el género, la valoración y la descripción del título marcado.

=== posters-ratings | setup | tmdb,omdb,mdblist,clave de api,sin pósteres,carátulas,imdb,valoración,tráiler,descripción,borrar clave,quitar clave,trakt,letterboxd
# Consigue pósteres, descripciones y valoraciones
¿Faltan imágenes? Dos claves gratuitas lo solucionan.
## ¿Lo necesitas?
Con un acceso Xtream, la app suele obtener imágenes y descripciones de tu proveedor. Con una dirección M3U simple normalmente no hay nada. Entonces ayuda una clave de TMDB.
## TMDB: pósteres, reparto, tráileres
1. Crea una cuenta gratuita en [themoviedb.org](https://www.themoviedb.org/signup) e inicia sesión.
2. Abre tu foto de perfil, luego **Settings > API** y solicita una clave para uso personal.
3. Copia la **API Key** de 32 caracteres. No el *Read Access Token*, que es largo.
4. En la tele abre [[Ajustes > Claves API]], introdúcela en *TMDB* y pulsa [[Guardar y comprobar]].
5. Reinicia la app una vez.
## OMDb: valoraciones de IMDb y Rotten Tomatoes
1. Solicita una clave **GRATUITA** en [omdbapi.com](https://www.omdbapi.com/apikey.aspx).
2. Pulsa el **enlace de activación** del correo. Sin él, la clave no funciona.
3. Introdúcela en *OMDb* en [[Ajustes > Claves API]].
## Cambiar o borrar una clave
Las claves se muestran como texto, así que puedes revisarlas. La **X** roja detrás de una clave la borra.
! Escribir claves con el mando no es divertido. [Abre la página en el móvil](phone-setup) y pégalas. Las claves se quedan en tu dispositivo.

=== categories-languages | setup | ocultar,categorías,idioma,filtro,grupos,demasiados canales,extranjero,géneros,ordenar,limpiar,prefijo,ordenar títulos,más nuevos primero,infantil,anime,categorías inteligentes,urdu,bengalí,portugués
# Oculta las categorías e idiomas que no necesitas
¿Miles de canales extranjeros? Deja solo los tuyos.
## Cargar solo tus idiomas
1. Abre [[Ajustes > Géneros y categorías > Idiomas del contenido]].
2. Desactiva los idiomas que no necesitas, o elige [[Solo mi idioma]].
3. La lista se carga de nuevo. Ahora es más pequeña y rápida.
La app lee el idioma en los nombres de las categorías, por ejemplo *TR |*. Los nombres que no conoce siguen visibles.
## Ordenarlo todo de una vez
1. Abre [[Ajustes > Listas]] y elige [[Ordenar la lista]].
2. Responde a las preguntas: países de la TV en directo, categorías que solo son líneas de separación, nombres legibles, canales repetidos, logos.
3. Nada cambia hasta que eliges [[Aplicar]]. [[Deshacer el orden]] lo recupera todo.
## Ocultar categorías sueltas
Abre [[Ajustes > Géneros y categorías > Mostrar y ocultar categorías]]. Busca un nombre, por ejemplo *Deportes*, y desactiva o activa todos los resultados de una vez. Funciona al instante.
Con muchas categorías es más rápido [en tu móvil](phone-setup), en *Configuración*.
{img:hide-categories|Mostrar y ocultar categorías}
## Ordenar por género
[[Géneros automáticos]] ordena películas y series en Drama, Comedia, Anime y demás. Necesita una [clave de TMDB](posters-ratings) y tarda unos minutos la primera vez.
## Categorías inteligentes, anime e infantil
En [[Ajustes > Géneros y categorías > Categorías inteligentes]] tienes colecciones como atracos o viajes en el tiempo. [[Sección de anime]] y [[Sección infantil]] añaden su propia entrada de menú. Todas necesitan una clave de TMDB, y la app pregunta antes de cargar nada.
## Nombres más cortos
[[Ajustes > Géneros y categorías > Limpiar títulos]] oculta etiquetas como *DE |* o *NF -* delante de los nombres. Puedes añadir las tuyas.
## Ordenar títulos
- **Una categoría:** usa el botón [[Esta categoría]] encima de los pósteres. [[Como en el resto]] lo deshace.
- **Todas las categorías:** abre los ajustes rápidos de la cabecera y usa [[Orden de los títulos]]. [[Orden de las categorías]] ordena los nombres de las categorías.

=== design-menu | setup | color,tema,tamaño de texto,fuente,más grande,barra lateral,menú,orden,pantalla de inicio,recortado,overscan,icono de la app,logo,diseños listos,estilo de tarjeta,página de la serie,restablecer ajustes
# Cambia el aspecto, el tamaño del texto y el menú
Hazlo más grande, más tranquilo o simplemente tuyo.
| Quieres | Ve a |
| Hacer todo más grande o más pequeño | [[Ajustes > Diseño y color > Tamaño de pantalla]] |
| Cambiar los colores | [[Ajustes > Diseño y color > Tema de color]] |
| Elegir un estilo más tranquilo | [[Ajustes > Diseño y color > Estilo]] |
| Cambiar todo el aspecto de una vez | [[Ajustes > Diseño y color > Diseños listos]] |
| Elegir otro icono de la app | [[Ajustes > Diseño y color > Icono de la app]] |
| Cambiar la disposición de la página de series | [[Ajustes > Vista > Página de la serie]] |
| Tarjetas de canal de colores | [[Ajustes > TV en directo y guía > Canales > Estilo de tarjetas]] |
| Corregir una imagen recortada en el borde | [[Ajustes > Diseño y color > Ajustar borde de pantalla]] |
| Ordenar u ocultar entradas del menú | [[Ajustes > Menú]] |
| Elegir las filas de la pantalla de inicio | [[Ajustes > Personalizar inicio]] |
| Mover el menú a la derecha o arriba | [[Ajustes > Menú > Posición]] |
{img:design|Diseño y color}
Diseños listos: 8 completos cambian colores, letra y estilo; 15 solo cambian los colores. Algunos dispositivos muestran el icono nuevo solo tras reiniciar.
## ¿Algo salió mal?
Cada página de ajustes tiene [[Restablecer esta página]] abajo. Restablece todos los ajustes de esa página y ninguno más. [[Ajustes > Restablecer todo]] lo hace en todas las páginas. Tus listas, favoritos e historial se quedan.

=== profiles-parental | setup | niños,hijos,pin,adultos,18,perfil,quién ve,bloqueo,perfil infantil,control parental,foto de perfil,pin olvidado,clasificación por edad,perfil principal
# Perfiles y control parental
Favoritos separados para cada persona, y un PIN para el contenido para adultos.
## Añadir un perfil
1. Abre [[Ajustes > Perfiles]] y elige [[Añadir perfil]].
2. Activa [[Preguntar al iniciar: ¿quién está viendo?]] si la app debe preguntar cada vez.
3. Con [[Elegir imagen]] le pones una imagen al perfil.
Cada perfil tiene su propio historial, favoritos, descargas y control parental. Trakt también se conecta por perfil. La lista es la misma para todos. Al eliminar un perfil se borran todos sus datos.
## Añadir un perfil infantil
Un perfil infantil solo muestra películas y series hasta la edad que elijas y los canales que tú selecciones. No hay menú ni ajustes.
1. Introduce una [clave de TMDB](posters-ratings). Sin ella, la app no conoce las edades recomendadas.
2. Abre [[Ajustes > Perfiles]] y elige [[Añadir perfil infantil]]. Elige la edad máxima.
3. Pon un PIN al perfil principal si no tiene. **Apúntalo.**
4. Elige [[Permitir clasificaciones por edad]] y luego [[Elegir canales para niños]].
Para salir, elige [[Salir del perfil infantil]] e introduce el PIN del perfil principal. También después de reiniciar.
! ¿Has olvidado el PIN? La única salida es borrar los datos de la app en los ajustes del dispositivo y restaurar una [copia de seguridad](backup-transfer). Haz una antes. El perfil infantil solo bloquea esta app, no la tele.
## Ocultar el contenido para adultos
1. Abre [[Ajustes > Control parental]].
2. Activa [[Ocultar contenido para adultos]].
3. Elige [[Establecer PIN]] para que nadie pueda desactivarlo después.
! El filtro busca palabras como *XXX*, *Adult* o *18+* en los nombres. No lo detecta todo. Compruébalo tú antes de que los niños usen la app.
## Bloquear otros perfiles
Pon un PIN a tu propio perfil con [[Añadir PIN]]. Solo se podrá abrir con ese PIN. ¿Quieres que la app lo pida en cada inicio? Activa [[Pedir siempre el PIN al iniciar]].

=== boomer-mode | setup | sencillo,fácil,padres,abuelos,mayores,mosaicos grandes,salir,atascado,modo sencillo,boomer mode,modo para mayores,pin olvidado
# Modo sencillo: muy fácil para padres y abuelos
Mosaicos grandes, sin menú, sin búsqueda. Tú lo preparas y ellos solo eligen. Las versiones anteriores lo llamaban *Boomer Mode*.
## Configurarlo
1. Abre [[Ajustes > Modo sencillo]].
2. Usa [[Elegir canales]] para elegir los canales. Sin elección, se muestran tus favoritos.
3. Elige películas y series y el tamaño de los mosaicos.
4. Empieza con [[Iniciar el modo sencillo]].
{img:boomer-mode|El modo sencillo}
## Cómo salir
Elige [[Salir del modo sencillo]] abajo del todo, o mantén pulsado **Atrás durante 10 segundos**. Si [[PIN al salir]] está activado, introduce tu PIN. En el móvil, mantén pulsado el título de arriba.

=== autostart | setup | arrancar con la tele,inicio,abrir automáticamente,permiso,último canal,canal de inicio,mostrar sobre otras apps,adb,no se abre la página de ajustes
# Abrir la app al encender la tele
Y ir directamente a tu canal si lo quieres.
## Arrancar con la tele
1. Abre [[Ajustes > General > Al iniciar]] y activa [[Abrir al encender el dispositivo]].
2. Si falta un permiso, elige [[Abrir ajuste]] y permite *Mostrar sobre otras apps* para IPVIO Stream.
3. ¿No se abre nada? Elige [[Instrucciones]]. La app muestra el camino a mano, con una orden para el ordenador (adb).
4. Vuelve a la app. Comprueba el permiso por sí sola.
! Algunos dispositivos, por ejemplo ciertos modelos de Fire TV, lo siguen bloqueando. La app no puede cambiar eso.
## Arrancar con un canal
- **El último canal:** activa *Reproducir el último canal al iniciar* en [[Ajustes > General]].
- **Siempre el mismo canal:** mantén **OK** sobre el canal y elige [[Establecer como canal de inicio]].

=== vpn | setup | vpn,wireguard,kill switch,conf,dirección ip,dns,reconectar,vpn desconectada,túnel
# Usar una VPN en la app
Envía el tráfico por tu proveedor de VPN, con tu propio archivo WireGuard.
## Prepararla
1. Descarga un **archivo WireGuard** (.conf) de tu proveedor de VPN. Los archivos OpenVPN no funcionan.
2. Abre [[Ajustes > General > DNS & VPN]].
3. Elige [[Elegir archivo de WireGuard]], o [[Iniciar importación por Wi-Fi]] para enviar el archivo desde el móvil.
4. Elige [[Conectar VPN]] y acepta la pregunta de Android.
! La app no incluye ningún servicio VPN. No la hemos probado en todos los dispositivos.
## Dos interruptores útiles
- [[Conectar al abrir la app]]: la app se conecta sola en cada inicio.
- [[Kill switch]]: sin la VPN, esta app no usa internet. Solo protege esta app, no reproductores externos, otras apps ni el dispositivo.
Ambos están desactivados al principio. Funcionan mejor juntos.
## Si algo no funciona
? ¿Qué muestra la tele?
= «VPN desconectada»
Tu tráfico ya no pasa por la VPN. Muchas veces otra app de VPN ha tomado el control, porque Android solo permite una a la vez. Ciérrala y elige [[Volver a conectar]].
= «El servidor VPN no responde»
La app no tiene internet en este momento.
1. Elige [[Volver a conectar]].
2. ¿Nada? El servidor está caído o el archivo es antiguo. Descarga de tu proveedor de VPN un archivo para otro servidor.
= «No se encontró el nombre del servidor VPN»
Comprueba internet en la tele. Si otras apps funcionan, descarga un archivo nuevo de tu proveedor de VPN.
= «VPN no conectada»
El kill switch bloquea internet en la app. Elige [[Volver a conectar]], o [[Continuar sin VPN]] si ahora no la necesitas.
= «No se pudo conectar la VPN. Ver Ajustes > General > DNS & VPN.»
La app no pudo conectarse al iniciar. Abre la página y elige [[Conectar VPN]]. Puede que Android vuelva a pedir permiso.
= La app avisa de que el archivo no envía todo el tráfico por la VPN
El archivo solo cubre una parte del tráfico. El kill switch no protege del todo en ese caso. Pide a tu proveedor de VPN un archivo para todo el tráfico.
= Sin vídeo, listas ni imágenes con el kill switch activado
La VPN no está conectada. Tampoco se reproducen entonces los vídeos de un servidor en casa. Las grabaciones y actualizaciones con la app cerrada también se detienen.

=== own-servers | setup | jellyfin,tvheadend,nas,webdav,carpeta de red,smb,servidor en casa,servidor multimedia,servidor propio
# Tu propio servidor: Jellyfin, Tvheadend, carpeta de red
Solo para quien tiene un servidor en casa, por ejemplo en un ordenador o NAS.
Todo está en [[Ajustes > Listas > Servidores propios]].
! Estas funciones no se han probado con todos los servidores. [Avísanos](report-problem) si algo no funciona.
## Jellyfin: tus propias películas y series
1. Elige [[Abrir Jellyfin]].
2. Introduce la dirección, por ejemplo *192.168.1.10:8096*, y tu nombre y contraseña.
3. Elige una película o un episodio. Empieza donde lo dejaste en el servidor.
La app solo lee: tu progreso no se devuelve a Jellyfin.
## Tvheadend: tele por antena, cable o satélite
Añade la lista de canales de Tvheadend como lista M3U, por ejemplo *http://192.168.1.10:9981/playlist/channels*. La guía de TV llega sola. No se admite el acceso con nombre y contraseña.
## Carpeta de red para grabaciones
1. Elige [[Configurar carpeta]].
2. Introduce la dirección WebDAV, por ejemplo *http://192.168.1.10/webdav/recordings*, y el acceso.
3. Con [[Copiar grabaciones automáticamente]] se copia cada grabación terminada, solo con Wi-Fi o LAN.
Las carpetas compartidas de Windows (SMB) no funcionan. Con *http* en lugar de *https*, el acceso y la grabación cruzan tu red sin cifrar.

=== backup-transfer | setup | copia de seguridad,restaurar,tele nueva,mover,segundo dispositivo,transferir,exportar,contraseña de la copia,cifrada,restaurar listas,contraseña olvidada,memoria usb
# Pasar todo a una tele nueva
Lleva listas, favoritos e historial contigo. No necesitas cuenta.
## En la tele antigua
1. Abre [[Ajustes > Copia de seguridad > Móvil (Wi-Fi)]].
2. Elige [[Iniciar transferencia por Wi-Fi]] y escanea el código QR con tu móvil.
3. ¿Quieres llevarte las listas? En la tele, elige [[Permitir listas con contraseña]] y escribe una contraseña de al menos 8 caracteres.
4. Descarga la copia en el móvil.
## En la tele nueva
1. Instala la app. En la pantalla *Añadir lista* elige [[Restaurar copia de seguridad]] y luego [[Desde un móvil u ordenador (Wi-Fi)]].
2. Sube el archivo desde el móvil. Si contiene listas, escribe la contraseña en la tele. La app se reinicia y todo está ahí.
Una pantalla de inicio vacía también ofrece [[Restaurar copia de seguridad]], y más tarde lo encuentras en [[Ajustes > Copia de seguridad]]. Para una memoria USB, usa allí la pestaña [[Archivo]].
{img:backup|La página de copia de seguridad}
! Sin la contraseña nadie puede abrir las listas de la copia. Las versiones anteriores a la 1.7 no las restauran desde un archivo así. Las copias antiguas no están cifradas y contienen tus contraseñas. No se las envíes a nadie.
## Qué no está en la copia
El PIN del control parental, la clave de MDBList, las grabaciones, las descargas y el icono de la app. La dirección de tu propia guía de TV solo está en la copia cifrada de Google Drive.
¿Quieres que varias teles se mantengan sincronizadas todo el tiempo? Usa [Google Drive](google-drive).

=== google-drive | setup | sincronizar,nube,google,varias teles,sincronización en vivo,contraseña,dispositivos,copia diaria,copia automática,sincronizar listas,sincronizar ajustes,deshacer sincronización
# Mantén varias teles sincronizadas con Google Drive
Los favoritos y el historial te siguen de habitación en habitación.
## Conectar
1. Abre [[Ajustes > Copia de seguridad > Google Drive]].
2. Elige [[Conectar con Google]]. La tele muestra un código.
3. En tu móvil abre **google.com/device**, introduce el código y confirma.
4. Activa *Live sync*.
5. Haz lo mismo en cada tele.
*Live sync* y [[Copia de seguridad automática diaria]] son dos interruptores distintos. ¿La copia diaria dejó de hacerse tras una actualización? Vuelve a activarla.
## Sincronizar más que favoritos e historial
En [[Sincronizar más áreas]] también puedes activar las listas y accesos, tus listas propias, las categorías ocultas, el orden, la guía de TV, los perfiles y los ajustes. Hazlo en cada tele.
- Los cambios de otros dispositivos se aplican en el siguiente inicio. Con [[Reiniciar ahora]] es al momento.
- ¿Algo ha ido mal? Elige [[Deshacer los últimos cambios aplicados]].
- La sincronización nunca elimina listas ni perfiles.
## ¿También las listas?
Las listas y las claves de API solo se guardan si lo quieres. Se cifran con una **contraseña de sincronización** de al menos 8 caracteres. Usa la misma contraseña en todos los dispositivos.
! Si olvidas la contraseña de sincronización, las listas de Drive ya no se pueden leer. Ni siquiera nosotros podemos.
La app solo ve su propia carpeta *IPVIO Stream Sync* en tu Drive.

=== playlist-not-loading | fix | cargando,error,401,403,404,512,884,tiempo de espera,servidor no encontrado,xtream,stalker,interrumpido,incompleta,faltan títulos tras cargar,429,458
# La lista no se carga
El mensaje de la tele ya te dice mucho.
## ¿Qué muestra la tele?
? Elige tu mensaje
= Acceso denegado (401 o 403) {401 403}
El servidor no acepta tu acceso.
1. Revisa el nombre de usuario y la contraseña letra a letra. Las mayúsculas importan.
2. Comprueba si tu suscripción sigue activa.
3. ¿El acceso funciona en otra app? Entonces [infórmanos del problema](report-problem). Algunos proveedores bloquean ciertas apps.
¿Sigue rechazado? Algunos proveedores solo aceptan un [identificador](add-playlist) concreto. Con un portal Stalker, prueba *Campos vacíos: Enviar vacío*.
= No encontrado (404) o servidor no encontrado {404 dns}
La dirección está mal o ya no es válida.
1. Busca errores al escribir, espacios y un puerto que falte, como *:8080*.
2. Pide a tu proveedor la dirección actual.
= 512 o conexión rechazada {512 refused}
El servidor te rechaza. Normalmente la dirección es antigua o está bloqueada. Pide a tu proveedor la dirección actual.
= Tiempo de espera, sin conexión o 5xx {timeout 5xx}
1. Abre otra app, por ejemplo YouTube, para comprobar tu internet.
2. Reinicia el router y la tele.
3. Si internet funciona, el problema está en el proveedor. Vuelve a intentarlo en una hora.
= El proveedor limita las conexiones (429, 458, 509) {429 458 509}
1. Cierra IPVIO y otros reproductores en todos tus dispositivos.
2. Espera un minuto y vuelve a cargar la lista.
= El certificado no coincide, o la conexión segura falló {tls}
Pide a tu proveedor la dirección actual. Comprueba también que la fecha y la hora de la tele son correctas.
= Demasiado grande para la memoria de este dispositivo {memory}
Carga menos idiomas. La app lo ofrece directamente con *Elegir idiomas*. Más en [Ocultar categorías e idiomas](categories-languages).
= No hay suficiente espacio libre {storage}
Borra las apps que no uses en la tele y vuelve a intentarlo.
= El portal no devolvió canales {portal empty}
Revisa la dirección MAC con tu proveedor. Suele empezar por *00:1A:79*.
= La lista llegó incompleta
El proveedor solo envió una parte de la lista.
1. Cierra la app en otros dispositivos que usen el mismo acceso.
2. Espera unos minutos y vuelve a cargar la lista.
3. ¿Sigue incompleta? Elimina la lista y añádela de nuevo. La app empieza entonces de cero.
= Carga sin fin
Las listas grandes pueden tardar varios minutos la primera vez. Si durante mucho tiempo no pasa nada, cancela y elige solo tus idiomas y categorías.
## ¿Sigue sin funcionar?
Prueba el acceso en otro dispositivo. Si también falla allí, solo tu proveedor puede ayudar.

=== channel-not-playing | fix | canal,pantalla negra,no arranca,conexión perdida,reintentando,máximo de conexiones,401,403,458,sin conexión,imagen congelada,otro dispositivo,drm,widevine,intentar de nuevo,otra fuente,averiado,kill switch
# Un canal o una película no se reproduce
Primero averigua si es un solo canal o todos.
## ¿Qué pasa?
? ¿Es un canal o todos?
= Solo este canal o película
Probablemente el proveedor lo ha caído.
1. Espera unos minutos y vuelve a intentarlo.
2. Mantén **OK** sobre el canal y elige otra [[Calidad]] si la hay.
3. Elige [[Recargar]] en [[Ajustes > Listas]]. Es posible que el proveedor haya cambiado la dirección.
= Todos los canales
1. Comprueba tu internet con otra app.
2. ¿Estás viendo en otro dispositivo? Muchas suscripciones permiten solo **una conexión**. Cierra allí la reproducción y espera un minuto.
3. Comprueba si tu suscripción ha caducado: [[Ajustes > Listas]] muestra la fecha si tu proveedor la envía.
4. ¿Hay una VPN activa? Desactívala para probar, o actívala si tu proveedor la necesita. Con el [kill switch](vpn) activado no se reproduce nada mientras la VPN no esté conectada.
5. ¿Error 403 en todos los canales, pero la lista se carga? [Instala la última versión](update-fails). Si sigue igual, pon un [identificador](add-playlist) que tu proveedor acepte.
= Las películas funcionan, la TV en directo no
A menudo se usan todas las conexiones. Desactiva [[Vista previa en directo en la pantalla de inicio]] en [[Ajustes > Reproductor > Red y tasa de imágenes]]. Usa una segunda conexión.
= Hay sonido pero la pantalla está negra
Tu dispositivo puede no admitir este formato de vídeo. Prueba una [[Calidad]] más baja. Si activaste *Tunneled playback*, desactívalo.
= Dice una y otra vez "Connection lost, retrying"
El flujo se corta. Ve a [La imagen se entrecorta o se para](buffering).
= Dice «Puede que otro dispositivo esté usando la conexión – reintentando …»
1. Detén otros dispositivos que usen el mismo acceso.
2. Espera. La app lo intenta sola, con pausas más largas.
= La imagen se congela y el sonido sigue
La app reinicia la imagen por sí sola. Si pasa a menudo, elige una [[Calidad]] más baja.
= El canal está protegido (DRM)
Los canales con ClearKey funcionan. Widevine y PlayReady no, y la app no puede cambiarlo.
= El canal tiene un aviso o ha desaparecido
Falló varias veces. Con [[Ajustes > Reproductor > Fuente y calidad > Volver a probar los canales rotos]] la app prueba esos canales una vez por semana. Déjalo desactivado si tu acceso solo permite una conexión y usas varios dispositivos.
= Sin imagen o con muchos tirones aunque internet va rápido
Activa [[Ajustes > Reproductor > Fuente y calidad > Decodificador FFmpeg para vídeo H.264]]. Solo funciona en dispositivos que tienen este decodificador.
## ¿Qué mensaje muestra la tele?
? Elige tu mensaje
= Acceso denegado (401 o 403) {401 403}
1. Revisa tu suscripción. Puede haber caducado: [[Ajustes > Listas]] muestra la fecha si tu proveedor la envía.
2. Revisa el nombre de usuario y la contraseña. ¿Tu proveedor te ha dado otros? Entonces cámbialos en la lista.
3. Desactiva la VPN para probar, o actívala si tu proveedor la necesita.
= Este canal o título rechaza el acceso (403) {geo}
Tu acceso está bien. Este suele estar disponible solo en algunos países o solo en la web de la cadena. Prueba otro canal. Si también falla, mira *Acceso denegado*.
= Ya no existe (404 o 410) {404 410}
Tu proveedor lo ha quitado o lo ha cambiado de sitio. Elige [[Recargar]] en [[Ajustes > Listas]] y vuelve a intentarlo.
= Máximo de conexiones alcanzado (429, 458, 509) {429 458 509}
1. Cierra IPVIO y otros reproductores en todos tus dispositivos.
2. Espera un minuto y vuelve a intentarlo.
3. ¿Pasa a menudo? Desactiva [[Vista previa en directo en la pantalla de inicio]] en [[Ajustes > Reproductor > Red y tasa de imágenes]]. Usa una segunda conexión.
= El servidor rechaza la conexión (512) {512}
La dirección del servidor suele ser antigua o estar bloqueada. Pide a tu proveedor la dirección actual.
= El proveedor tiene un problema (500 a 599) {5xx}
Aquí solo puedes esperar. Vuelve a intentarlo más tarde o elige otro canal.
= Sin conexión con el proveedor {timeout}
1. Abre otra app, por ejemplo YouTube, para comprobar tu internet.
2. Reinicia el router y la tele.
3. ¿Funciona internet? Entonces el servidor del proveedor está caído. Vuelve a intentarlo más tarde.
= El certificado no coincide {tls}
Pide a tu proveedor la dirección actual. Comprueba también que la fecha y la hora de la tele son correctas.
= Este dispositivo no puede reproducir el formato, o el flujo está dañado {format}
1. Mantén **OK** sobre el canal o título y elige una [[Calidad]] más baja, por ejemplo HD en lugar de 4K.
2. Si activaste *Tunneled playback*, desactívalo.
3. Prueba otro canal. Si solo falla este, el flujo está roto en el proveedor.
= El portal no devolvió una dirección de reproducción {portal}
Espera unos minutos y vuelve a intentarlo. Si sigue igual, pregunta a tu proveedor si tu dirección MAC sigue activa.
! ¿No está tu mensaje? Mira [Qué significan los mensajes de error](error-messages).
## Los botones debajo del mensaje
| Botón | Qué hace |
| Reintentar | Inicia otra vez el canal o título |
| Otra fuente | Usa otra fuente del mismo título, si la hay |
| Canal anterior | Vuelve al canal que veías antes |
| Atrás | Cierra el reproductor |
Si un canal no arranca, estos botones aparecen tras unos 30 a 50 segundos. La app sigue intentándolo en segundo plano.

=== error-messages | fix | error,código,401,403,404,410,429,458,509,512,500,503,certificado,formato,dañado,vpn desconectada,vpn no conectada,grabación interrumpida,incompleta,otro dispositivo,enviar vacío
# Qué significan los mensajes de error
Busca tu número o tu texto. La mayoría de los errores vienen del proveedor, no de la app.
| Mensaje | Significado | Qué hacer |
| 401 / 403 Acceso denegado | Acceso incorrecto o suscripción caducada | Revisa el acceso, pregunta al proveedor |
| 404 / 410 Ya no existe | El canal o título se ha retirado | [Recarga](playlist-not-loading) la lista |
| 429 / 458 / 509 Máximo de conexiones | Demasiados dispositivos a la vez | Cierra los otros dispositivos, espera un minuto |
| Puede que otro dispositivo esté usando la conexión – reintentando … | Tu acceso se usa en otro dispositivo | Deténlo allí. La app sigue intentándolo |
| 512 Conexión rechazada | Dirección del servidor antigua o bloqueada | Pide la dirección actual |
| 500 a 599 | El proveedor tiene un problema | Vuelve a intentarlo más tarde |
| Sin conexión con el proveedor | Internet o el servidor están caídos | Revisa internet, el router y la VPN |
| El certificado no coincide | La dirección no encaja con el servidor | Pide la dirección actual |
| No se puede reproducir este formato de vídeo | Demasiado para este dispositivo | Elige una calidad más baja, HD en lugar de 4K |
| El flujo está dañado o no es compatible | Flujo roto | Prueba otra calidad u otro canal |
| No hay suficiente espacio libre | La tele está llena | Borra las apps que no uses |
| Contenido demasiado grande para la memoria | Lista demasiado grande | [Carga menos idiomas](categories-languages) |
| La lista llegó incompleta. Inténtalo de nuevo más tarde. | El proveedor solo envió una parte | [Cárgala otra vez más tarde](playlist-not-loading) |
| El portal ha rechazado el inicio de sesión. Comprueba la dirección y la dirección MAC. | La dirección del portal o la MAC es incorrecta | Revisa ambas y prueba [*Enviar vacío*](add-playlist) |
| Grabación interrumpida | Almacenamiento lleno, límite de 4 GB o sin conexión | [Mira grabaciones](rewind-record) |
| VPN no conectada | El kill switch bloquea internet en la app | [Vuelve a conectar la VPN](vpn) |
| VPN desconectada | La VPN ha terminado | [Vuelve a conectar la VPN](vpn) |
| El servidor VPN no responde | El servidor VPN está caído o es incorrecto | [Prueba otro servidor](vpn) |
## ¿Quién puede solucionarlo?
La app solo muestra lo que envía tu proveedor. Con 401, 403, 458, 512 y 5xx solo puede ayudar el proveedor.

=== buffering | fix | tirones,retraso,búfer,congelado,internet lento,círculo de carga,4k,temblor,wifi,canal de reserva,canal alternativo,lectura anticipada,cambiar calidad,películas que se paran
# La imagen se entrecorta o se para
Normalmente es la conexión. Pruébala en este orden.
## Prueba rápida
1. Prueba **otro canal**. Si ese va bien, el primer canal es el problema.
2. Elige una **calidad más baja**. 4K necesita mucha velocidad.
3. Acerca la tele al router o usa un **cable de red**.
4. Reinicia el router y la tele.
## Ajustes que ayudan
| Ajuste | Dónde |
| Búfer más grande | [[Ajustes > Reproductor > Red y tasa de imágenes > Búfer (para internet lento)]] |
| Esperar más tiempo tras una pausa | [[Ajustes > Reproductor > Red y tasa de imágenes > Reintentos automáticos]], elige *Más* |
| Limitar la calidad | [[Ajustes > Reproductor > Fuente y calidad]] |
| Cambiar de calidad automáticamente | [[Ajustes > Reproductor > Fuente y calidad > TV en directo: otra calidad si se entrecorta]] |
| Cargar las películas con más antelación | [[Ajustes > Reproductor > Red y tasa de imágenes > Más precarga para películas (beta)]] |
| Aliviar un stick débil | [[Ajustes > General > Rendimiento del dispositivo > Dispositivo poco potente]] |
La lectura anticipada solo funciona con Android 8.1 o posterior y más de 3 GB de memoria. Cubre cortes breves. No ayuda si tu conexión siempre es demasiado lenta.
## Elegir tu propio canal de reserva
Si un canal va a tirones, se cuelga o no arranca, la app puede pasar a un canal que tú elijas.
1. Mantén **OK** sobre el canal y elige [[Elegir canal de reserva]].
2. Mantén **OK** sobre el otro canal y elige *Usar como reserva de «…»*.
3. Activa [[TV en directo: otra calidad si se entrecorta]], mira la tabla de arriba.
Puedes elegir hasta tres. La app solo vuelve cuando cambias de canal.
## ¿Solo por la noche?
Entonces el proveedor o tu línea de internet están saturados. Un búfer más grande ayuda un poco. Lo demás depende del proveedor.
## ¿La imagen tiembla en las películas, sin cargar?
Activa [[Ajustar velocidad de fotogramas]] en la misma página del reproductor.

=== no-sound | fix | sonido,audio,silencio,bajo,mudo,volumen,ac3,dts,dolby,barra de sonido,alto,desincronizado,retraso de audio,sonido antes,sonido después,el sonido se para
# No hay sonido, o el sonido está muy bajo
A menudo basta con una pista de audio equivocada.
## No hay sonido en absoluto
? ¿Dónde falta el sonido?
= Solo en la pantalla de inicio
Es lo previsto. La pequeña vista previa de la pantalla de inicio siempre está en silencio.
= En un canal o una película
Abre [[Audio y subtítulos]] en el reproductor y elige **otra pista de audio**.
= En toda la app
1. Revisa el volumen y el silencio de la tele **y** de la barra de sonido.
2. ¿Pulsaste silencio en el mando del móvil? Púlsalo otra vez.
3. Pon [[Ajustes > Audio y subtítulos > Nivelación de sonido]] en *Desactivado* para probar.
4. Reinicia la tele.
= También en otras apps
Entonces el problema es la tele o el cable. Revisa la salida de sonido en los ajustes de la tele.
## Muy bajo, o las voces se entienden mal
Abre [[Ajustes > Audio y subtítulos > Nivelación de sonido]] y elige *Clear speech*. *Night mode* hace más suaves las escenas ruidosas.
## El sonido y la imagen no coinciden
Abre [[Ajustes]] en el reproductor y cambia [[Retraso de audio]]. Vale para todos los títulos de este dispositivo.
## El reproductor se pausa solo
Otra app o un asistente de voz ha tomado el sonido. Pulsa reproducir para seguir.

=== guide-empty | fix | sin epg,guía vacía,programa equivocado,hora equivocada,xmltv,sin información,zona horaria,guías públicas,xz,gz,desfase,una hora de diferencia,horas desplazadas,configurar guía
# La guía de TV está vacía o es incorrecta
Tres causas distintas, tres soluciones rápidas.
? ¿Qué pasa?
= La guía está vacía en todos los canales
1. Espera unos minutos después de cargar la lista.
2. Elige [[Configurar guía]] en la guía vacía, o abre [[Ajustes > TV en directo y guía > Guía de TV]], y elige [[Recargar]].
3. ¿Sigue vacía? Puede que tu proveedor no envíe guía. Si tiene una **dirección XMLTV**, introdúcela allí y elige [[Guardar y cargar]]. Sirven archivos terminados en .xml, .gz y .xz.
4. ¿Sin dirección? Elige hasta tres países en [[Guías de TV libres]], en la misma página. Esta colección gratuita rellena los canales sin guía. Puede desaparecer en cualquier momento.
= Solo algunos canales están vacíos o muestran otro programa
1. Mantén **OK** sobre el canal.
2. Elige [[Elegir guía de TV …]].
3. Elige el canal que coincida, aunque el nombre sea un poco distinto.
= Todas las horas están desfasadas varias horas
1. Comprueba la [[Zona horaria]] en [[Ajustes > Idioma y región]].
2. ¿Está activado [[Corregir automáticamente la zona horaria de la guía]] en [[Ajustes > TV en directo y guía > Guía de TV]]? La app compara la guía con la guía breve de tu proveedor y muestra la corrección detectada. No cambia tu propia guía de TV.
= Las horas solo fallan en un canal
1. Mantén **OK** sobre el canal y elige *Desfase horario en la guía de TV …*.
2. Elige la fila con el programa que se emite ahora de verdad.
= Los canales de eventos no tienen guía
La app puede leer el partido y la hora en el nombre del canal. [Cómo activarlo](tv-guide)

=== titles-missing | fix | desaparecido,no encontrado,buscar,canales desaparecidos,series,episodios,categorías que faltan,ha desaparecido,ocultos por tu selección,cargar todo,incompleta,filtro del portal,seguir buscando
# Faltan canales, películas o series
A menudo solo están filtrados.
## Revisa en este orden
1. **Idiomas:** abre [[Ajustes > Géneros y categorías > Idiomas del contenido]]. ¿Está activado el idioma?
2. **Categorías:** ¿la categoría está oculta en [[Mostrar y ocultar categorías]]?
3. **Control parental:** [[Ocultar contenido para adultos]] también puede ocultar títulos por error.
4. **Selección al añadir:** mira tu lista en [[Ajustes > Listas]]. ¿Dice que tu selección oculta entradas? Abre [[Elegir contenido]] y elige [[Cargar todo]].
5. **Títulos averiados:** ¿está activado [[Ocultar títulos rotos]] en [[Ajustes > Reproductor > Fuente y calidad]]?
6. **Actualizar:** elige [[Recargar]] en [[Ajustes > Listas]].
## ¿Siguen faltando?
Elige [[Recargar la lista desde cero]] en [[Ajustes > Listas]]. Tus favoritos y accesos se quedan.
¿La app dijo que la lista llegó incompleta? [Qué hacer entonces](playlist-not-loading)
## Usas un portal Stalker
Al principio la app solo carga una parte de cada categoría. Usa la **búsqueda**: también encuentra títulos en el portal. La página de búsqueda muestra cuánto lleva el índice de títulos. Puedes buscar en todo antes de que termine.
Un filtro en una categoría sigue buscando solo. Si pregunta, elige [[Seguir buscando]].
## Tu lista desaparece tras reiniciar
Actualiza a la última versión y vuelve a cargar la lista. Si vuelve a pasar, por favor [infórmanos](report-problem).

=== app-slow | fix | lenta,lag,lentitud,se cierra,memoria,fire tv stick,congela,almacenamiento,caché
# La app va lenta o se cierra
Los sticks pequeños tienen poca memoria. Estos pasos ayudan más.
1. Abre [[Ajustes > General > Rendimiento del dispositivo]] y elige [[Dispositivo poco potente]]. Así se desactivan las animaciones y las vistas previas.
2. Carga [menos idiomas y categorías](categories-languages). Con listas grandes, esto ayuda más que nada.
3. Reinicia la tele: desenchúfala durante diez segundos.
4. Libera espacio. Borra apps que no uses y vacía la caché en [[Ajustes > Almacenamiento > Caché]].
5. [Instala la última versión](update-fails).
! Después de una actualización, la app ordena tu lista una vez en segundo plano. Déjala abierta unos minutos.
¿Sigue cerrándose? [Envíanos el informe](report-problem). Muestra qué ha pasado.

=== phone-page | fix | qr,la página no se abre,código incorrecto,bloqueado,sin conexión,wifi,red de invitados,código de 6 dígitos,pide otra vez el código
# La página del móvil no se abre
En la mayoría de los casos, el móvil y la tele no están en la misma red.
## Revisa esto
1. El móvil y la tele usan la **misma Wi-Fi**. No una red de invitados ni datos móviles.
2. **VPN desactivada** en el móvil.
3. La app está **abierta** en la tele.
4. Escribe a mano la dirección que aparece bajo el código QR, exactamente como se muestra y con *http://*.
| Mensaje | Qué hacer |
| Código incorrecto | Vuelve a leer el código de 6 dígitos en la tele. Cambia al reiniciar la app |
| Bloqueado | Demasiados códigos incorrectos. Espera un minuto |
| El dispositivo no está conectado a una Wi-Fi | Conecta primero la tele a tu red doméstica |
## ¿Sigue sin funcionar?
Algunos routers separan los dispositivos entre sí. Busca *AP isolation* o *client isolation* en el router y desactívalo.

=== update-fails | fix | actualización,instalar,firma,play protect,bloqueado,dañino,fuentes desconocidas,no instalada
# Instala una actualización, o arregla una que falla
Tus listas y favoritos se quedan cuando instalas sobre la versión anterior.
## Actualizar
1. Abre [[Ajustes > Actualizaciones]].
2. Elige [[Buscar actualización ahora]] y luego [[Descargar e instalar]].
## Si falla
? ¿Qué dice la tele?
= No permitido / apps desconocidas
Permite [[Install unknown apps]] para **IPVIO Stream** en los ajustes de la tele. [Dónde encontrarlo](install).
= La firma no coincide
Tu versión instalada viene de otra fuente. Primero [haz una copia de seguridad](backup-transfer), después desinstálala e instala la [versión oficial](install).
= Play Protect bloquea la app
Comprueba que descargaste el archivo oficial. Si confías en él, elige [[Install anyway]] en *Más detalles*. Algunas cajas no ofrecen esto. Todavía no tenemos solución para ellas.
= Descarga incompleta o suma de comprobación incorrecta
Revisa el espacio libre y vuelve a intentarlo. Si vuelve a fallar, usa el código de Downloader **4200542**.
! No desinstales la app sin copia de seguridad. Al desinstalar se borran listas, favoritos y grabaciones.

=== report-problem | fix | error,contacto,ayuda,soporte,reddit,github,informar,diagnóstico,registro
# Informar de un problema
¿Nada ayudó? Entonces necesitamos saber lo que ve tu tele.
## Obtener el informe
1. Abre [[Ajustes > Diagnóstico]].
2. Elige [[Abrir en el móvil]] y escanea el código QR.
3. Copia el texto en tu móvil.
El informe no contiene direcciones, nombres de usuario ni contraseñas.
## Enviarlo
{report}
Escribe qué hiciste, qué pasó y qué dispositivo usas. **No publiques nunca la dirección de tu lista ni tu acceso.**

=== privacy | about | privacidad,datos,rastreo,cookies,seguridad,cifrado,trakt,almacenamiento,contraseña,vpn,kill switch,incógnito,iptv-org,epgshare01,jellyfin,webdav,live sync
# Privacidad y seguridad
Qué hacen la app y esta web con tus datos.
## La app
IPVIO Stream es gratuita y de código abierto (GPL-3.0). No tiene cuentas propias ni servidor propio. El desarrollador no recibe tus datos, y la app no tiene analítica ni publicidad.
## Lo que se queda en tu dispositivo
- Las listas y sus datos de acceso, los favoritos, el historial de visualización, los ajustes y las claves de API se guardan solo en tu dispositivo.
- Las direcciones de las listas con sus datos de acceso se cifran con el almacén de claves de Android, donde el dispositivo lo tiene. Sin almacén de claves se guardan sin cifrar.
- Una copia de seguridad solo se crea cuando la pides. Tú eliges adónde va: un archivo, tu móvil o tu propio Google Drive si lo activas. Las listas de una copia se cifran con tu contraseña. Las copias hechas antes de la versión 1.7 no están cifradas.
- «Seguir viendo» se guarda y se sincroniza sin direcciones de emisión. Las copias hechas con la versión 1.5.8 o anterior aún las contienen, y con ellas tu acceso. Borra esos archivos.
- **Modo incógnito:** mientras está activado, la app no guarda historial, puntos de reanudación, marcas de visto ni búsquedas. Tu proveedor sigue viendo lo que reproduces.
## A qué se conecta la app
- **Tu proveedor de listas** recibe las peticiones necesarias para reproducir y listar el contenido.
- **GitHub**: la app busca allí las actualizaciones.
- **TMDB, OMDb y los servicios de subtítulos** solo se usan con claves que introduces tú. Reciben los títulos que buscas. TheIntroDB no necesita clave.
- **MDBList** (opcional): con una clave, la app envía IDs de títulos y direcciones de listas a api.mdblist.com para obtener valoraciones y elementos de listas. Sin clave no se envía nada. La clave se cifra en el dispositivo y no forma parte de las copias de seguridad.
- **Los servidores de respaldo Xtream** reciben el acceso de su lista. Añade solo direcciones en las que confíes.
- **TMDB, categorías inteligentes e infantil** (opcional): con tu permiso, la app pide a TMDB listas generales de títulos. Para la sección y el perfil infantil también pide la edad recomendada de los títulos infantiles y familiares, por su número de TMDB.
- **iptv-org** (opcional, desactivado al principio): logos de canales y datos abiertos de canales. Ese servidor y los servidores de los logos ven tu dirección IP.
- **epgshare01.online** (opcional, desactivado al principio): guías de TV públicas de los países que elijas. Ese servidor ve tu dirección IP.
- **Tus propios servidores** (opcional): Jellyfin recibe una vez tu nombre y contraseña, el modelo del dispositivo y la versión de la app. Una carpeta de red recibe tus grabaciones y el acceso que introduces. Las contraseñas y claves de acceso no están en ninguna copia.
- **Google Drive** (opcional): las copias y Live sync van a una carpeta de la app en tu propio Drive. Las listas, accesos y claves de API solo llegan allí cifrados con tu contraseña de sincronización. Los nombres de categorías ocultas, listas y perfiles, y los ajustes, no están cifrados allí.
- **Códigos QR de ayuda:** la tele no envía nada. El enlace contiene el tema, el código de error, el idioma, la versión de la app y el modelo del dispositivo.
## Trakt (opcional)
IPVIO Stream usa Trakt, pero Trakt no la respalda ni la certifica. Está desactivado hasta que lo conectes en [[Ajustes > Importar y Trakt]].
- La app lee tus películas y episodios vistos y tu lista de pendientes. **Solo lee** y nunca cambia tu cuenta de Trakt. Cada perfil tiene su propia conexión.
- Los títulos se comparan con tu lista en el dispositivo. No se envía nada a ningún sitio excepto a Trakt.
- Inicias sesión en trakt.tv en tu móvil. Trakt entonces envía el móvil a una [página de este sitio web](https://emrodev.github.io/IPVIO-Stream/trakt-callback/) que solo muestra un código de un solo uso y no guarda ni envía nada.
- El token de acceso y el de actualización se cifran con el almacén de claves de Android. Sin almacén de claves no se guarda nada y el inicio de sesión se rechaza. Los tokens no forman parte del archivo de copia de seguridad.
- [[Desconectar Trakt]] en la misma página revoca el token en Trakt y lo borra del dispositivo.
## Lo que debes saber
- Las páginas del **mando en el móvil** usan HTTP sin cifrar en tu red local y solo están protegidas por un código de 6 dígitos. Úsalas solo en tu propia Wi-Fi de confianza. Quien tenga el código puede, por ejemplo, ver y cambiar direcciones de listas, que pueden contener contraseñas. Otras personas en la misma red pueden leer lo que escribes en el móvil.
- Las **conexiones sin cifrar** están permitidas en la app, porque muchos proveedores de IPTV sirven sus flujos por HTTP sin cifrar.
- **Problemas de certificado:** si un certificado no coincide con el nombre del servidor, la app puede pasar de HTTPS a HTTP sin avisar. Esto se usa para el acceso de Stalker, así que los datos de acceso pueden enviarse sin cifrar.
- **VPN:** el kill switch está desactivado al principio. Sin él, el tráfico sigue sin VPN si se corta el túnel. Solo protege esta app, no reproductores externos ni otras apps. [Más sobre la VPN](vpn)
- **Servidor DNS propio:** el DNS normal envía sin cifrar los nombres de los servidores visitados. Usa una dirección https para consultas cifradas. El ajuste no cubre el flujo de vídeo.
Todo lo conocido está en las [notas de seguridad](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/SECURITY.md). Esta página es un resumen de ellas y de la [política de privacidad](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/PRIVACY.md).
## Este sitio web
- Sin cookies, sin analítica, sin publicidad. Las páginas, las fuentes y las imágenes vienen todas de este sitio web.
- El **almacenamiento local** de tu navegador guarda una sola cosa: el idioma, si pulsas el selector de idioma.
- El **almacenamiento de sesión** guarda la versión de la app, el dispositivo y el código de error de un código QR de la app, para rellenar un informe de problema. El navegador lo borra al cerrar la pestaña.
- La **búsqueda** se ejecuta en tu navegador.
- El **informe de problema** no envía nada por sí solo. Si eliges Reddit o GitHub, tu texto forma parte del enlace que se abre allí.
- El sitio está alojado en **GitHub Pages**. GitHub recibe lo que recibe cualquier servidor web, como tu dirección IP y la dirección de la página, incluido lo que añade un código QR de la app. Consulta la [declaración de privacidad de GitHub](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
## Preguntas
Pregunta en [GitHub](https://github.com/Emrodev/IPVIO-Stream/issues). No publiques nunca la dirección de tu lista ni tu acceso.

=== verify-apk | about | verificar,apk,firma,certificado,sha-256,suma de comprobación,atestación,auténtico,oficial
# Verifica el APK
Comprueba que tu IPVIO-Stream.apk está firmado por el proyecto.
Necesitas un ordenador y el archivo descargado. El archivo oficial está en la [página de versiones](https://github.com/Emrodev/IPVIO-Stream/releases/latest).
## Comprobar el certificado
Cada APK publicado está firmado con el certificado del proyecto. El resumen SHA-256 de ese certificado es:
```
e447a64b67fa17ad8caf0372e93e8b52fc9809b9e4c17c75e8477538ebe8b560
```
Para comprobar un archivo descargado:
```
apksigner verify --print-certs IPVIO-Stream.apk
```
La línea *certificate SHA-256 digest* debe mostrar el resumen de arriba. *apksigner* forma parte de las herramientas de compilación del Android SDK.
! Si el resumen es distinto, no instales el archivo.
## Comprobar la compilación (opcional)
Las versiones compiladas por GitHub Actions también llevan una atestación de procedencia, que muestra que el archivo se compiló desde este repositorio con su flujo de publicación. Compruébala con la [CLI de GitHub](https://cli.github.com/):
```
gh attestation verify IPVIO-Stream.apk --repo Emrodev/IPVIO-Stream
```
Las versiones publicadas antes de añadir el paso de atestación no tienen atestación.
Siguiente paso: [instala la app](install).

=== quick-start-tv | start | tv,tele,primer inicio,mando,principiante,configurar,lista de prueba,fire tv,google tv,android tv
# Inicio rápido en la tele
De la instalación al primer canal, paso a paso. Solo necesitas la tele y el mando.
! IPVIO Stream no ofrece contenido. Sin un proveedor de IPTV no hay canales, películas ni series. La app es solo un reproductor.
Con el móvil es más rápido: escanea con él el código QR de la tele y escribe allí la dirección. Los demás pasos son iguales.
## 1. Consigue la dirección de tu lista
Tu proveedor te da una dirección web (M3U), o un servidor, nombre de usuario y contraseña (Xtream). Sin uno de ellos la app no muestra canales.
¿Solo quieres probarlo? Usa la lista pública de prueba: https://iptv-org.github.io/iptv/index.m3u
Es una lista pública y gratuita de un proyecto de la comunidad. Tiene unos 11.000 canales de internet, no solo ejemplos. No la operamos nosotros, y muchos canales dejan de funcionar o cambian. Úsala solo para probar la app.
## 2. Instala la app en la tele
IPVIO Stream funciona en Fire TV, Google TV y Android TV. Aquí ves cómo instalarla: [Instalar la app](install).
## 3. Abre Add playlist
Abre IPVIO Stream en la tele y elige [[Añadir lista]].
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 4. Introduce la lista
Elige [[Escribir aquí]], luego [[Enlace M3U]] (o [[Xtream-Login]]). Escribe la dirección o los datos de acceso con el mando. Elige [[Añadir]]. Después la tele muestra un diálogo "Choose on the phone" con un código QR. También puedes seguir sin móvil: elige [[Elegir en el televisor]] para cerrarlo y continuar.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 5. Elige países y carga los canales
La tele muestra la pantalla «¿De qué países quieres ver algo?». Al principio está todo seleccionado. Quita los países que no necesites y elige [[Cargar]]. Con [[Elegir categorías sueltas]] eliges con más detalle, con [[Elegir en el móvil]] lo haces en el móvil, y [[Cargar todo]] se salta la pregunta. Con menos países carga más rápido. Espera a que aparezca la lista de canales.
{img:quick-countries|The country screen}
## 6. Si no pasa nada
- **"Not found (404) or server not found"**: la dirección es incorrecta o la tele no llega al servidor. Revisa la dirección letra por letra. Más información: [La lista no se carga](playlist-not-loading).
