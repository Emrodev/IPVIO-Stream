package com.ipvio.stream

/**
 * Sports sources next to ESPN (T-356): the competitions TheSportsDB and the CFL feeds deliver. Pure Kotlin (no Android imports).
 * League list taken from VesperTV `lib/models/sports.dart` (https://github.com/NoXqc/VesperTV, GPL-3.0-only).
 * [Extra.path] is stored with favorites: never change it for an existing entry. It starts with the sport, because tables pick
 * their columns by that part.
 */
object SportSourceLogic {
    const val ESPN = 0
    const val SPORTSDB = 1
    const val CFL = 2

    const val TEAM = 0
    const val RACE = 2
    const val FIGHT = 3

    class Extra(
        val name: String, val path: String, val catName: String, val sport: String, val kind: Int,
        val source: Int, val dbId: String, val logo: String
    )

    private fun row(name: String, prefix: String, id: String, cat: String, sport: String, kind: Int, badge: String) =
        Extra(name, "$prefix/sportsdb.$id", cat, sport, kind, SPORTSDB, id, "https://r2.thesportsdb.com/images/media/league/badge/$badge")

    val LEAGUES: List<Extra> = listOf(
        Extra("CFL", "football/cfl", "American Football", "nfl", TEAM, CFL, "", "https://cflscoreboard.cfl.ca/favicon.png"),
        row("Boxing", "boxing", "4445", "Kampfsport", "boxing", FIGHT, "j14hx41784791003.png"),
        row("BKFC", "boxing", "4567", "Kampfsport", "boxing", FIGHT, "7pngwh1564344078.png"),
        row("WWE", "wrestling", "4444", "Kampfsport", "wrestling", FIGHT, "ywtxyv1453504109.png"),
        row("AEW", "wrestling", "4563", "Kampfsport", "wrestling", FIGHT, "zb3zn01708517335.png"),
        row("MotoGP", "racing", "4407", "Motorsport", "motogp", RACE, "gg3c201768486075.png"),
        row("Primera Federación (Group 1)", "soccer", "5086", "Fußball", "soccer", TEAM, "bnkh2y1689803190.png"),
        row("Primera Federación (Group 2)", "soccer", "5088", "Fußball", "soccer", TEAM, "pseiy91689803230.png"),
        row("Segunda Federación (Group 1)", "soccer", "5087", "Fußball", "soccer", TEAM, "7hgkcr1689804228.png"),
        row("Segunda Federación (Group 2)", "soccer", "5089", "Fußball", "soccer", TEAM, "2d0pgi1689804233.png"),
        row("Segunda Federación (Group 3)", "soccer", "5090", "Fußball", "soccer", TEAM, "bhav7f1689804239.png"),
        row("Segunda Federación (Group 4)", "soccer", "5091", "Fußball", "soccer", TEAM, "hzl3601689804245.png"),
        row("Segunda Federación (Group 5)", "soccer", "5092", "Fußball", "soccer", TEAM, "ushxxf1689804250.png"),
        row("Tercera Federación (Group 1)", "soccer", "5538", "Fußball", "soccer", TEAM, "wc70fv1735915594.png"),
        row("Tercera Federación (Group 2)", "soccer", "5539", "Fußball", "soccer", TEAM, "hfblqs1735916034.png"),
        row("Tercera Federación (Group 3)", "soccer", "5540", "Fußball", "soccer", TEAM, "v45ir61735917052.png"),
        row("Tercera Federación (Group 4)", "soccer", "5541", "Fußball", "soccer", TEAM, "r35jgo1735917693.png"),
        row("Tercera Federación (Group 5)", "soccer", "5542", "Fußball", "soccer", TEAM, "ykql4g1735918078.png"),
        row("Tercera Federación (Group 6)", "soccer", "5543", "Fußball", "soccer", TEAM, "y52wn81735918718.png"),
        row("Tercera Federación (Group 7)", "soccer", "5544", "Fußball", "soccer", TEAM, "bvvgps1735919293.png"),
        row("Tercera Federación (Group 8)", "soccer", "5545", "Fußball", "soccer", TEAM, "ij9mb01735919692.png"),
        row("Tercera Federación (Group 9)", "soccer", "5546", "Fußball", "soccer", TEAM, "qbzkul1735920629.png"),
        row("Tercera Federación (Group 10)", "soccer", "5547", "Fußball", "soccer", TEAM, "3lvp0z1735922316.png"),
        row("Tercera Federación (Group 11)", "soccer", "5548", "Fußball", "soccer", TEAM, "59jb781735922834.png"),
        row("Tercera Federación (Group 12)", "soccer", "5549", "Fußball", "soccer", TEAM, "7dlq8p1735923150.png"),
        row("Tercera Federación (Group 13)", "soccer", "5550", "Fußball", "soccer", TEAM, "olsh461735923475.png"),
        row("Tercera Federación (Group 14)", "soccer", "5551", "Fußball", "soccer", TEAM, "k23gyr1735923988.png"),
        row("Tercera Federación (Group 15)", "soccer", "5552", "Fußball", "soccer", TEAM, "epkzlm1735924518.png"),
        row("Tercera Federación (Group 16)", "soccer", "5553", "Fußball", "soccer", TEAM, "xzvjrk1735925534.png"),
        row("Tercera Federación (Group 17)", "soccer", "5554", "Fußball", "soccer", TEAM, "zoenwp1735943116.png"),
        row("Tercera Federación (Group 18)", "soccer", "5555", "Fußball", "soccer", TEAM, "r4o5j81735943458.png"),
        row("Ekstraklasa", "soccer", "4422", "Fußball", "soccer", TEAM, "l3jovw1516960585.png"),
        row("Polish I liga", "soccer", "4661", "Fußball", "soccer", TEAM, "kf2y521760289353.png"),
        row("Romanian Liga I", "soccer", "4691", "Fußball", "soccer", TEAM, "x9ordh1662657856.png"),
        row("Romanian Liga II", "soccer", "4665", "Fußball", "soccer", TEAM, "m7b7xt1580764061.png"),
        row("Croatian HNL", "soccer", "4629", "Fußball", "soccer", TEAM, "bgo85e1781975278.png"),
        row("Serbian SuperLiga", "soccer", "4671", "Fußball", "soccer", TEAM, "lu8cvs1578940052.png"),
        row("Bulgarian First League", "soccer", "4626", "Fußball", "soccer", TEAM, "nujbma1730047938.png"),
        row("Greek Super League 2", "soccer", "4640", "Fußball", "soccer", TEAM, "kosnhq1698212674.png"),
        row("Chilean Primera B", "soccer", "4899", "Fußball", "soccer", TEAM, "t1vndf1738858796.png"),
        row("Campeonato Baiano", "soccer", "5684", "Fußball", "soccer", TEAM, "ehk7hw1756631450.png"),
        row("UEFA Youth League", "soccer", "5417", "Fußball", "soccer", TEAM, "fz8b671705073849.png"),
        row("Serie A Women", "soccer", "5205", "Fußball", "soccer", TEAM, "4jzsvd1755765302.png"),
        row("EuroLeague", "basketball", "4546", "Basketball", "basketball", TEAM, "7xjtuy1554397263.png"),
        row("EuroCup Basketball", "basketball", "4547", "Basketball", "basketball", TEAM, "w54nor1554757326.png"),
        row("Basketball Champions League", "basketball", "4548", "Basketball", "basketball", TEAM, "6dfp5j1576751638.png"),
        row("Greek Basket League", "basketball", "4452", "Basketball", "basketball", TEAM, "z39ouv1667032625.png"),
        row("Mexican LNBP", "basketball", "5119", "Basketball", "basketball", TEAM, "4ik2mh1782888850.png"),
        row("Liga Mexicana de Béisbol", "baseball", "5064", "Baseball", "mlb", TEAM, "ri85ae1778742910.png"),
        row("Liga Mexicana del Pacífico", "baseball", "5109", "Baseball", "mlb", TEAM, "vefg091641808224.png"),
        row("American Hockey League", "hockey", "4738", "Eishockey", "nhl", TEAM, "bm25ej1582197507.png"),
        row("ECHL", "hockey", "4916", "Eishockey", "nhl", TEAM, "im9a7w1783325344.png"),
        row("QMJHL / LHJMQ", "hockey", "5161", "Eishockey", "nhl", TEAM, "8jqk3a1786013896.png"),
        row("Elite Ice Hockey League", "hockey", "4381", "Eishockey", "nhl", TEAM, "b3ohv51743268423.png"),
        row("Super League", "rugby", "4415", "Rugby & Cricket", "rugby", TEAM, "gp2sfv1641835011.png"),
        row("RFL Championship", "rugby", "4589", "Rugby & Cricket", "rugby", TEAM, "t5nqmu1765970321.png"),
        row("PDC Darts", "darts", "4554", "Darts & Snooker", "darts", FIGHT, "isf07m1555602216.png")
    )

    /**
     * Leagues of the extra sources the score alerts ask (names). ESPN is asked for every team league as before; TheSportsDB has a
     * small free limit, so only switched-on leagues with a favorite team ([favTeamPaths]) and leagues of a picked game.
     */
    fun alertLeagues(favTeamPaths: Collection<String>, pinnedKeys: Collection<String>, offNames: Collection<String>): List<String> {
        val pinned = pinnedKeys.map { it.substringBefore('|') }.toSet()
        return LEAGUES.filter { it.name in pinned || (it.path in favTeamPaths && it.name !in offNames) }.map { it.name }
    }
}
