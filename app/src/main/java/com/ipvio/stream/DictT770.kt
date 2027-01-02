package com.ipvio.stream

// T-770 (#699): the AI help notebook on Settings > Help.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val NOTEBOOK_TITLE = "KI-Hilfe (NotebookLM)"
internal const val NOTEBOOK_OPEN = "KI-Hilfe im Browser öffnen"
internal const val NOTEBOOK_NOTE = "Antworten können falsch sein. Ein Dienst von Google, der eine Google-Anmeldung verlangen kann."

/** Registers the rows of DictT770. Called once at app start (see Lang.kt). */
fun loadT770Texts() {
    I18nCore.load(DictT770)
}

val DictT770 = """
KI-Hilfe (NotebookLM)¦AI help (NotebookLM)¦Yapay zekâ yardımı (NotebookLM)¦AI pomoć (NotebookLM)¦AI pomoć (NotebookLM)¦AI помоћ (NotebookLM)¦Ayuda con IA (NotebookLM)¦Aide par IA (NotebookLM)¦Aiuto IA (NotebookLM)¦AI-hulp (NotebookLM)¦مساعدة بالذكاء الاصطناعي (NotebookLM)¦Pomoc AI (NotebookLM)¦AI 帮助（NotebookLM）¦Ajuda com IA (NotebookLM)¦עזרה מבוססת AI ‏(NotebookLM)¦Допомога ШІ (NotebookLM)
KI-Hilfe im Browser öffnen¦Open the AI help in the browser¦Yapay zekâ yardımını tarayıcıda aç¦Otvori AI pomoć u pregledniku¦Otvori AI pomoć u pregledniku¦Отвори AI помоћ у прегледачу¦Abrir la ayuda con IA en el navegador¦Ouvrir l’aide par IA dans le navigateur¦Apri l’aiuto IA nel browser¦AI-hulp in de browser openen¦فتح المساعدة بالذكاء الاصطناعي في المتصفح¦Otwórz pomoc AI w przeglądarce¦在浏览器中打开 AI 帮助¦Abrir a ajuda com IA no navegador¦פתיחת עזרת ה-AI בדפדפן¦Відкрити допомогу ШІ в браузері
Antworten können falsch sein. Ein Dienst von Google, der eine Google-Anmeldung verlangen kann.¦Answers can be wrong. This is a Google service and it may ask you to sign in with Google.¦Yanıtlar yanlış olabilir. Bu bir Google hizmetidir ve Google ile oturum açmanızı isteyebilir.¦Odgovori mogu biti netačni. Ovo je Googleova usluga i može tražiti prijavu putem Googlea.¦Odgovori mogu biti netočni. Ovo je Googleova usluga i može tražiti prijavu putem Googlea.¦Одговори могу бити нетачни. Ово је Google услуга и може тражити пријаву преко Google-а.¦Las respuestas pueden ser erróneas. Es un servicio de Google y puede pedirte iniciar sesión en Google.¦Les réponses peuvent être fausses. C’est un service de Google qui peut demander une connexion Google.¦Le risposte possono essere sbagliate. È un servizio di Google e può chiedere l’accesso con Google.¦Antwoorden kunnen fout zijn. Dit is een dienst van Google die om aanmelden bij Google kan vragen.¦قد تكون الإجابات خاطئة. هذه خدمة من Google وقد تطلب تسجيل الدخول بحساب Google.¦Odpowiedzi mogą być błędne. To usługa Google, która może poprosić o zalogowanie na konto Google.¦回答可能有误。这是 Google 的服务，可能要求登录 Google 账号。¦As respostas podem estar erradas. É um serviço do Google e pode pedir o login com o Google.¦התשובות עלולות להיות שגויות. זהו שירות של Google וייתכן שתתבקשו להתחבר עם Google.¦Відповіді можуть бути хибними. Це сервіс Google, який може попросити увійти в обліковий запис Google.
"""
