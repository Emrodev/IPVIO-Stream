package com.ipvio.stream.desktop.player

/** mpv for tests: properties are a plain map, loads and commands are recorded, events are sent by the test. */
class FakeMpvEngine : MpvEngine {
    val properties = HashMap<String, String>()
    val options = LinkedHashMap<String, String>()
    val loads = ArrayList<Pair<String, Map<String, String>>>()
    val commands = ArrayList<List<String>>()
    val writes = ArrayList<String>()
    var closed = 0
    var refuse: Set<String> = emptySet()
    private val listeners = ArrayList<(MpvEvent) -> Unit>()

    override fun option(name: String, value: String): Boolean {
        if (name in refuse) return false
        options[name] = value
        return true
    }

    override fun load(url: String, options: Map<String, String>) {
        loads.add(url to options)
    }

    override fun command(vararg args: String): Boolean {
        commands.add(args.toList())
        return true
    }

    override fun property(name: String): String? = properties[name]

    override fun setProperty(name: String, value: String): Boolean {
        writes.add("$name=$value")
        properties[name] = value
        return true
    }

    override fun observe(name: String, onChange: (String?) -> Unit): AutoCloseable = AutoCloseable {}

    override fun events(onEvent: (MpvEvent) -> Unit): AutoCloseable {
        listeners.add(onEvent)
        return AutoCloseable { listeners.remove(onEvent) }
    }

    fun emit(event: MpvEvent) = listeners.toList().forEach { it(event) }

    override fun close() {
        closed++
        listeners.clear()
    }
}

/** A clock the test moves by hand. */
class FakeClock(var now: Long = 1_000_000L) : () -> Long {
    override fun invoke(): Long = now
    fun advance(ms: Long) {
        now += ms
    }
}
