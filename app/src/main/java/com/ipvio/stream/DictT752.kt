package com.ipvio.stream

// T-752: how early the reminders of the Sports Hub come.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val SPORT_LEAD = "Zeitpunkt der Erinnerung"
internal const val SPORT_LEAD_HELP = "Gilt für markierte Spiele und Sendungen und für den Hinweis „Dein Team spielt gleich“."

/** Registers the rows of DictT752. Called once at app start (see Lang.kt). */
fun loadT752Texts() {
    I18nCore.load(DictT752)
}

val DictT752 = """
Zeitpunkt der Erinnerung¦Reminder time¦Hatırlatma zamanı¦Vrijeme podsjetnika¦Vrijeme podsjetnika¦Време подсетника¦Momento del recordatorio¦Moment du rappel¦Momento del promemoria¦Tijdstip van de herinnering¦وقت التذكير¦Czas przypomnienia¦提醒时间¦Momento do lembrete¦מועד התזכורת¦Час нагадування
Gilt für markierte Spiele und Sendungen und für den Hinweis „Dein Team spielt gleich“.¦Applies to games and shows you marked and to the alert “Your team plays soon”.¦İşaretlediğin maçlar ve yayınlar ile “Takımın birazdan oynuyor” bildirimi için geçerlidir.¦Važi za označene utakmice i emisije i za obavijest „Tvoj tim uskoro igra“.¦Vrijedi za označene utakmice i emisije i za obavijest „Tvoj tim uskoro igra“.¦Важи за означене утакмице и емисије и за обавештење „Твој тим ускоро игра“.¦Se aplica a los partidos y programas marcados y al aviso «Tu equipo juega pronto».¦S'applique aux matchs et émissions marqués et à l'alerte « Ton équipe joue bientôt ».¦Vale per le partite e i programmi segnati e per l'avviso «La tua squadra gioca a breve».¦Geldt voor gemarkeerde wedstrijden en programma's en voor de melding "Je team speelt zo".¦ينطبق على المباريات والبرامج التي حددتها وعلى تنبيه «فريقك سيلعب قريبًا».¦Dotyczy zaznaczonych meczów i programów oraz powiadomienia „Twoja drużyna wkrótce gra”.¦适用于你标记的比赛和节目，以及“你的球队即将比赛”提示。¦Vale para os jogos e programas marcados e para o aviso “Seu time joga em breve”.¦חל על משחקים ותוכניות שסימנת ועל ההתראה "הקבוצה שלך משחקת בקרוב".¦Діє для позначених матчів і передач та для підказки «Твоя команда грає незабаром».
"""
