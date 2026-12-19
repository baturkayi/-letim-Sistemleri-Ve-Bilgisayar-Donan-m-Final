# CPU Çizelgeleme Simülatörü

**UYB207 – İşletim Sistemleri Final Projesi**
Batur Kayı Pınarbaşı – B2380.010044

İşletim sistemindeki CPU çizelgeleyicisinin (CPU scheduler) hazır kuyruğundaki
prosesleri hangi sırayla çalıştırdığını görsel olarak simüle eden bir Java (Swing) uygulaması.

![Ekran görüntüsü](docs/ekran-goruntusu.png)

## Desteklenen algoritmalar

| Algoritma | Tür | Seçim kuralı |
|---|---|---|
| FCFS – İlk Gelen İlk Çalışır | Kesmesiz | En erken varan proses |
| SJF – En Kısa İş Önce | Kesmesiz | Çalışma süresi en kısa proses |
| SRTF – Kalan Süresi En Kısa | Kesmeli | Kalan süresi en kısa proses; daha kısası gelirse CPU el değiştirir |
| Öncelik | Kesmesiz | En yüksek öncelikli proses (küçük sayı = yüksek öncelik) |
| Öncelik (Kesmeli) | Kesmeli | Daha yüksek öncelikli proses gelirse çalışan kesilir |
| Round Robin | Kesmeli | Her proses en fazla *quantum* kadar çalışır, sonra kuyruğun sonuna döner |

Eşitlik durumunda önce varış zamanı, sonra girdi sırası esas alınır.

## Özellikler

- Proses tablosu: varış zamanı, çalışma süresi (burst) ve öncelik düzenlenebilir; rastgele veri üretilebilir.
- Gantt şeması zaman ilerledikçe **adım adım animasyonla** çizilir; CPU'nun boş kaldığı aralıklar "BOŞ" olarak gösterilir.
- Her proses için başlama, bitiş, **dönüş (turnaround)**, **bekleme (waiting)** ve **yanıt (response)** süreleri.
- Ortalama süreler, CPU kullanım oranı ve bağlam değişimi (context switch) sayısı.
- Aynı girdiyle **tüm algoritmaların karşılaştırma grafiği**; en düşük ortalama bekleme süresi ★ ile işaretlenir.

Kullanılan formüller:

```
Dönüş süresi   = Bitiş zamanı − Varış zamanı
Bekleme süresi = Dönüş süresi − Çalışma süresi
Yanıt süresi   = İlk CPU'ya çıkış − Varış zamanı
```

## Çalıştırma

Java 17 veya üzeri gerekir.

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out CpuSchedulerSimulator            # grafik arayüz
java -cp out CpuSchedulerSimulator --konsol   # terminalde tüm algoritmaların sonuçları
```

Windows'ta `calistir.bat`, Linux/macOS'ta `./calistir.sh` dosyası da derleyip çalıştırır.

## Testler

Algoritmalar, *Silberschatz – Operating System Concepts* kitabındaki bilinen örneklerle doğrulanır
(FCFS ort. bekleme 17, SJF 7, SRTF 6.5, Öncelik 8.2, RR q=4 için 5.67):

```bash
javac -encoding UTF-8 -d out src/*.java test/*.java
java -cp out SchedulerTest
```

## Proje yapısı

```
src/
  CpuSchedulerSimulator.java   Ana pencere (Swing arayüz, animasyon)
  Scheduler.java               Çizelgeleme algoritmaları
  Process.java                 Proses (varış, burst, öncelik)
  GanttBlock.java              Gantt şemasındaki bir zaman aralığı
  ProcessResult.java           Proses bazında sonuçlar
  SimulationResult.java        Ortalamalar, CPU kullanımı, bağlam değişimi
  GanttPanel.java              Gantt şeması çizimi
  ComparisonChartPanel.java    Algoritma karşılaştırma grafiği
  ConsoleRunner.java           Terminal çıktısı
  Palette.java                 Renkler
test/
  SchedulerTest.java           Ders kitabı örnekleriyle doğrulama
```

## Örnek çıktı (Round Robin, q = 3)

| Proses | Varış | Burst | Bitiş | Dönüş | Bekleme |
|---|---|---|---|---|---|
| P1 | 0 | 7 | 18 | 18 | 11 |
| P2 | 2 | 4 | 17 | 15 | 11 |
| P3 | 4 | 1 | 10 | 6 | 5 |
| P4 | 5 | 4 | 19 | 14 | 10 |
| P5 | 6 | 3 | 16 | 10 | 7 |

Aynı girdide ortalama bekleme süresi SRTF'de 3.80 ile en düşük, Round Robin'de 8.80 ile en yüksektir;
buna karşılık Round Robin ortalama yanıt süresini (3.60) FCFS'e (5.80) göre kısaltır.
