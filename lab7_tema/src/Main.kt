import java.io.File
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

data class HistoryLogRecord(val timestamp: Long, val commandLine: String): Comparable<HistoryLogRecord> {
    override fun compareTo(other: HistoryLogRecord): Int {
        return this.timestamp.compareTo(other.timestamp)
    }
}
fun extrage50Inregistrari(cale: String): List<HistoryLogRecord>{
    //se salveaza toate inregistrarile
    val inregistrari = mutableListOf<HistoryLogRecord>()
    val linii=File(cale).readLines()
    //variabilele locale care memoreaza
    var timestampCurent : Long ? =null
    var comandaCurenta: String?  = null
    //pentru a transforma textul intr un obiect de timp
    val data= DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss")
    for(linie in linii){
        if(linie.startsWith("Start-Date:")){
            val dataText= linie.substringAfter("Start-Date:").trim()
            val dataParsata = LocalDateTime.parse(dataText, data)
            //transforma in cate sec au trecut de la 1 ian 1970
            timestampCurent=dataParsata.toEpochSecond(ZoneOffset.UTC)
        }
        else if(linie.startsWith("Commandline:"))
        {
            comandaCurenta = linie.substringAfter("Commandline:").trim()
        }
        else if(linie.startsWith("End-Date:")){
            if(timestampCurent != null && comandaCurenta != null){
                inregistrari.add(HistoryLogRecord(timestampCurent, comandaCurenta))
            }
            //se reseteaza cand se ajunge la finalul unei inregistrari
            //o inregistrare se intinde pe mai multe linii
            timestampCurent=null
            comandaCurenta=null
        }

    }
    return inregistrari.takeLast(50)
}
//functia polimorfica marginita superior
fun <T: Comparable<T>> elementulMax(first: T, second: T): T{
    val k=first.compareTo(second)
    return if(k>=0) first else second
}
//inlocuirea unei inregistrari cu o alta inregistrare
fun inlocuire(deCautat:HistoryLogRecord, inlocuitor:HistoryLogRecord, map: MutableMap<*,HistoryLogRecord>){
    var cheie: Any? =null
    for(intrare in map){
        if(intrare.value==deCautat){
            cheie= intrare.key
            break
        }
    }
    if(cheie != null){
        val map2=map as MutableMap<Any,HistoryLogRecord>
        map2[cheie]=inlocuitor
        println("Obiectul a fost inlocuit")
    }
    else
        println("Obiectul nu a fost inlocuit")

}
fun main() {
    //afiseaza cele 50 de inregistrari
    val cale = "/var/log/apt/history.log"
    val inregistrari = extrage50Inregistrari(cale);
    var hashmap= HashMap<Long,HistoryLogRecord>()
    println("Numarul de inregistrari este ${inregistrari.size}")
    for (inregistrare in inregistrari) {
        hashmap[inregistrare.timestamp]=inregistrare
        println(inregistrare)
        println("Timestamp: ${inregistrare.timestamp}")
        println("Commandline: ${inregistrare.commandLine}\n")
    }
    //test afisare element maxim dintre 2
    val maiMare=elementulMax(inregistrari[0], inregistrari[1])
    println("Elementul mai mare din primele 2 afisate anterior")
    println(maiMare)
    println("Timestamp: ${maiMare.timestamp}")
    println("Commandline: ${maiMare.commandLine}\n")
    println("Inainte de inlocuire")
    for (key in hashmap.keys){
        println("Key: ${key}")
        println("Commandline: ${hashmap[key]}\n")
    }
    val inregistrareTest=HistoryLogRecord(123456789L,"comanda_noua")
    inlocuire(inregistrari[0],inregistrareTest,hashmap)
    println("Dupa inlocuire")
    for (key in hashmap.keys){
        println("Key: ${key}")
        println("Inregistrare: ${hashmap[key]}\n")
    }
}