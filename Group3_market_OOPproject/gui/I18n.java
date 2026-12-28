package market.gui;

import market.news.DailyEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight bilingual localization manager (English / Turkish) with live UI listeners.
 * Keeps all original domain classes completely untouched.
 */
public final class I18n {
    public enum Lang { EN, TR }

    private static Lang current = Lang.EN;
    private static final List<Runnable> LISTENERS = new ArrayList<>();

    private static final Map<String, String> TR_UI = new HashMap<>();
    private static final Map<String, String> EN_UI = new HashMap<>();
    private static final Map<String, String> TR_PRODUCTS = new HashMap<>();
    private static final Map<String, String> TR_CATEGORIES = new HashMap<>();
    private static final Map<String, String> TR_ROLES = new HashMap<>();
    private static final Map<String, String> TR_HEADLINES = new HashMap<>();
    private static final Map<String, String> TR_DETAILS = new HashMap<>();
    private static final Map<String, String> TR_REVIEWS = new HashMap<>();
    private static final Map<String, String> TR_ENDINGS = new HashMap<>();

    static {
        // ---- UI Strings ----
        put("app.title", "Seven Days Market", "Yedi Gün Market");
        put("brand.line1", "SEVEN DAYS", "YEDİ GÜN");
        put("brand.line2", "MARKET SIMULATOR", "MARKET SİMÜLATÖRÜ");
        put("nav.menu", "MENU", "MENÜ");
        put("nav.overview", "Overview & News", "Genel Bakış & Haber");
        put("nav.stock", "Stock & Prices", "Stok & Fiyatlar");
        put("nav.staff", "Staff", "Personel");
        put("nav.reports", "Daily Reports", "Günlük Raporlar");
        put("nav.summary", "Weekly Summary", "Haftalık Özet");
        put("nav.newgame", "New Game", "Yeni Oyun");
        put("nav.exit", "Exit", "Çıkış");
        put("nav.credit", "Group 3  •  CEN203 OOP", "Grup 3  •  CEN203 OOP");

        put("sidebar.day", "DAY %d OF %d  •  %d DONE", "%d. GÜN / %d  •  %d BİTTİ");
        put("sidebar.done", "WEEK COMPLETE  (7 / 7)", "HAFTA TAMAMLANDI (7 / 7)");

        put("header.overview", "Morning Overview", "Sabah Genel Bakış");
        put("header.stock", "Stock & Prices", "Stok & Fiyatlar");
        put("header.staff", "Staff Management", "Personel Yönetimi");
        put("header.reports", "Daily Reports", "Günlük Raporlar");
        put("header.sub", "Day %d of %d  •  Fixed daily overhead: %d TL",
                "%d. Gün / %d  •  Günlük sabit gider: %d TL");
        put("header.sub.done", "Week finished — review results or start a new game",
                "Hafta tamamlandı — sonuçları inceleyin veya yeni oyun başlatın");
        put("header.cash", "CASH", "KASA");
        put("header.wages", "WAGES", "MAAŞLAR");
        put("header.perday", "/day", "/gün");
        put("header.open", "Open Store (Day %d)", "Mağazayı Aç (%d. Gün)");
        put("header.open.done", "Week Completed", "Hafta Tamamlandı");

        // Overview
        put("ov.kpi.cash", "CASH BALANCE", "KASA BAKİYESİ");
        put("ov.kpi.cash.sub", "Overhead: %d TL/day", "Sabit gider: %d TL/gün");
        put("ov.kpi.profit", "WEEKLY NET PROFIT", "HAFTALIK NET KÂR");
        put("ov.kpi.profit.sub", "%d of %d days completed", "%d / %d gün tamamlandı");
        put("ov.kpi.queue", "QUEUE COVERAGE", "KASA KAPASİTESİ");
        put("ov.kpi.cashier.one", "1 cashier", "1 kasiyer");
        put("ov.kpi.cashier.many", "%d cashiers", "%d kasiyer");
        put("ov.kpi.queue.nowait", "No wait  •  Clean: ~%d%%", "Bekleme yok  •  Temizlik: ~%%%d");
        put("ov.kpi.queue.wait", "~%d/70 leave  •  Clean: ~%d%%", "~%d/70 ayrılır  •  Temizlik: ~%%%d");
        put("ov.kpi.inv", "INVENTORY", "ENVANTER");
        put("ov.kpi.units", "%d units", "%d adet");
        put("ov.kpi.inv.all", "All %d products available", "%d ürünün tamamı stokta");
        put("ov.kpi.inv.out", "%d of %d out of stock", "%d / %d ürün tükendi");

        put("ov.news.title", "THE NEIGHBORHOOD POST", "MAHALLE GAZETESİ");
        put("ov.news.issue", "ISSUE %02d / 0%d", "SAYI %02d / 0%d");
        put("ov.news.effect", "TODAY'S EFFECT:", "BUGÜNÜN ETKİSİ:");
        put("ov.alerts.title", "Morning Alerts", "Sabah Uyarıları");
        put("ov.alerts.btn", "Go to Stock", "Stoka Git");
        put("ov.alerts.done.t", "Week complete!", "Hafta tamamlandı!");
        put("ov.alerts.done.d", "Review your final summary or start a new game.",
                "Haftalık özeti inceleyin veya yeni bir oyun başlatın.");
        put("ov.alerts.out.t", "Out of stock: %d/%d", "Tükenen ürün: %d/%d");
        put("ov.alerts.out.d", "Open Stock & Prices to restock before trading.",
                "Satış başlamadan önce Stok & Fiyatlar'dan sipariş verin.");
        put("ov.alerts.exp.t", "Expires today", "Bugün son günü");
        put("ov.alerts.exp.d", "%s (%d units) must be sold today.",
                "%s (%d adet) bugün satılmazsa zayi olacak.");
        put("ov.alerts.ok.t", "All clear", "Her şey yolunda");
        put("ov.alerts.ok.d", "No items expire today and every product is in stock.",
                "Bugün son günü olan ürün yok, tüm ürünler stokta.");

        put("ov.chart.title", "Weekly Performance", "Haftalık Performans");
        put("ov.chart.sub", "Daily sales revenue, net profit, and closing cash balance (hover bars for details)",
                "Günlük satış geliri, net kâr ve kapanış kasası (detay için çubukların üzerine gelin)");
        put("ov.chart.empty", "Open the store to start tracking daily sales, profit, and cash.",
                "Satış, kâr ve kasa grafiğini görmek için mağazayı açın.");
        put("ov.chart.sales", "Sales", "Satış");
        put("ov.chart.profit", "Net Profit", "Net Kâr");
        put("ov.chart.cash", "Closing Cash", "Kapanış Kasası");
        put("ov.quick.staff", "Manage Staff", "Personel");
        put("ov.quick.stock", "Stock & Prices", "Stok & Fiyatlar");
        put("ov.day.short", "D%d", "G%d");
        put("ov.day.label", "Day %d", "%d. Gün");

        // Stock
        put("stock.category", "Category:", "Kategori:");
        put("stock.allcat", "All Categories", "Tüm Kategoriler");
        put("stock.bulk", "Bulk Order (All)", "Toplu Sipariş (Tümü)");
        put("stock.target", "Restock to Target", "Hedefe Tamamla");
        put("stock.col.code", "Code", "Kod");
        put("stock.col.product", "Product", "Ürün");
        put("stock.col.category", "Category", "Kategori");
        put("stock.col.cost", "Cost", "Alış");
        put("stock.col.ref", "Ref", "Ref.");
        put("stock.col.price", "Price", "Fiyat");
        put("stock.col.off", "Off %", "İnd. %");
        put("stock.col.qty", "Qty", "Stok");
        put("stock.col.exp", "Exp", "SKT");
        put("stock.hint", "Cost = today's wholesale price  •  Price = customer pays  •  Exp = earliest last day of sale  •  Discounts reset at closing",
                "Alış = bugünkü toptan fiyat  •  Fiyat = müşteri öder  •  SKT = en yakın son satış günü  •  İndirimler gün sonunda sıfırlanır");
        put("stock.select", "Select a product", "Bir ürün seçin");
        put("stock.select.sub", "Click any row to edit price, discount, or order stock.",
                "Fiyat, indirim veya sipariş için bir satır seçin.");
        put("stock.meta", "%s  •  Shelf life: %d days  •  Ref: %d TL",
                "%s  •  Raf ömrü: %d gün  •  Ref: %d TL");
        put("stock.pays", "Customer pays: %d TL", "Müşteri fiyatı: %d TL");
        put("stock.pays.off", "Customer pays: %d TL (%d%% off)", "Müşteri fiyatı: %d TL (%%%d indirim)");
        put("stock.regular", "Regular Price (1 - 999 TL)", "Normal Fiyat (1 - 999 TL)");
        put("stock.saveprice", "Save Price", "Fiyatı Kaydet");
        put("stock.discount", "Today's Discount (0 - 90%)", "Günlük İndirim (0 - %90)");
        put("stock.applydisc", "Apply Discount", "İndirim Uygula");
        put("stock.orderunits", "Order Units (1 - 500)", "Sipariş Adedi (1 - 500)");
        put("stock.orderbtn", "Order Stock", "Stok Sipariş Et");
        put("stock.total", "Total: %s (%d TL/unit)", "Toplam: %s (%d TL/adet)");
        put("stock.overbudget", "  — Over budget", "  — Bütçe yetersiz");
        put("stock.msg.price", "%s price updated to %d TL.", "%s fiyatı %d TL olarak güncellendi.");
        put("stock.msg.disc", "%s discount set to %d%%. Today's price: %d TL.",
                "%s indirimi %%%d yapıldı. Bugünkü fiyat: %d TL.");
        put("stock.msg.ordered", "Added %d units of %s for %s.",
                "%d adet %s stoğa eklendi (%s).");
        put("stock.msg.bulk", "Ordered %d units across products for %s.",
                "Tüm ürünlerden toplam %d adet sipariş verildi (%s).");
        put("stock.msg.noneed", "No order needed — stock already meets target.",
                "Sipariş gerekmiyor — stoklar hedefe ulaşıyor.");
        put("stock.dlg.confirm.title", "Confirm Order", "Siparişi Onayla");
        put("stock.dlg.confirm.body", "Order %d units of %s\nWholesale price: %d TL/unit\nTotal cost: %s\n\nProceed with payment?",
                "%d adet %s sipariş edilsin mi?\nToptan fiyat: %d TL/adet\nToplam tutar: %s\n\nÖdemeyi onaylıyor musunuz?");
        put("stock.dlg.target.title", "Restock All Products to Target", "Tüm Ürünleri Hedefe Tamamla");
        put("stock.dlg.bulk.title", "Bulk Order (All Products)", "Toplu Sipariş (Tüm Ürünler)");
        put("stock.dlg.target.lbl", "Target quantity per product (1 - 100):",
                "Ürün başına hedef adet (1 - 100):");
        put("stock.dlg.bulk.lbl", "Units to add to every product (1 - 100):",
                "Her ürüne eklenecek adet (1 - 100):");
        put("stock.dlg.meet", "All products already meet or exceed %d units.",
                "Tüm ürünler zaten en az %d adet stokta.");
        put("stock.dlg.preview", "Order: %d units  •  Total: %s",
                "Sipariş: %d adet  •  Toplam: %s");
        put("stock.dlg.insufficient", "  (Insufficient cash!)", "  (Yetersiz kasa!)");
        put("stock.dlg.avail", "Available cash: %s", "Mevcut kasa: %s");
        put("stock.err.price", "Price must be between 1 and 999 TL.", "Fiyat 1 ile 999 TL arasında olmalıdır.");
        put("stock.err.funds", "Insufficient funds. The order was not placed.",
                "Yetersiz bakiye. Sipariş oluşturulmadı.");

        // Staff
        put("staff.kpi.size", "TEAM SIZE", "EKİP BÜYÜKLÜĞÜ");
        put("staff.kpi.size.sub", "Active team members", "Aktif çalışan");
        put("staff.kpi.wages", "DAILY WAGES", "GÜNLÜK MAAŞLAR");
        put("staff.kpi.wages.sub", "Due at closing", "Kapanışta ödenir");
        put("staff.kpi.cashiers", "CASHIERS", "KASİYERLER");
        put("staff.kpi.cashiers.ok", "No checkout line!", "Kasa kuyruğu yok!");
        put("staff.kpi.cashiers.wait", "~%d/70 leave queue", "~%d/70 kuyruktan ayrılır");
        put("staff.kpi.cleaners", "CLEANERS", "TEMİZLİKÇİLER");
        put("staff.kpi.cleaners.sub", "Est. cleanliness: %d%%", "Tahmini temizlik: %%%d");
        put("staff.roster", "Current Roster", "Mevcut Kadro");
        put("staff.dismiss", "Dismiss Selected", "Seçiliyi Çıkar");
        put("staff.col.no", "No", "No");
        put("staff.col.name", "Name", "Ad");
        put("staff.col.role", "Role", "Görev");
        put("staff.col.pay", "Daily Pay", "Günlük Ücret");
        put("staff.tip", "Tip: Each cashier reduces checkout queue loss by 10% (4 cashiers = 0% lost). Cleaners maintain store cleanliness.",
                "İpucu: Her kasiyer kuyruk kaybını %10 azaltır (4 kasiyer = %0 kayıp). Temizlikçiler mağaza temizliğini korur.");
        put("staff.hire.title", "Hire New Staff", "Yeni Personel Al");
        put("staff.hire.sub", "Changes apply immediately and affect today's wages.",
                "Değişiklikler hemen uygulanır ve bugünkü maaşlara yansır.");
        put("staff.hire.role", "Role", "Görev");
        put("staff.role.cashier.opt", "Cashier (600 TL / day)", "Kasiyer (600 TL / gün)");
        put("staff.role.cleaner.opt", "Cleaner (400 TL / day)", "Temizlikçi (400 TL / gün)");
        put("staff.hire.name", "Employee Name (1 - 12 characters)", "Çalışan Adı (1 - 12 karakter)");
        put("staff.hire.btn", "Hire Employee", "İşe Al");
        put("staff.guide.title", "Role Effects (per 70 visitors)", "Görev Etkileri (70 ziyaretçi başına)");
        put("staff.guide.cashier", "<b>Cashier (600 TL):</b> Cuts queue loss by 10 percentage points. 4 cashiers serve 100% of shoppers.",
                "<b>Kasiyer (600 TL):</b> Kuyruk kaybını 10 puan azaltır. 4 kasiyer tüm müşterilere hizmet verir.");
        put("staff.guide.cleaner", "<b>Cleaner (400 TL):</b> Adds +20 cleanliness points (capped at 100%).",
                "<b>Temizlikçi (400 TL):</b> Temizlik skorunu +20 puan artırır (en fazla %100).");
        put("staff.msg.hired", "Hired %s as %s.", "%s, %s olarak işe alındı.");
        put("staff.msg.dismissed", "Dismissed %s.", "%s işten çıkarıldı.");
        put("staff.msg.select", "Select an employee row to dismiss.", "Çıkarmak için bir çalışan seçin.");
        put("staff.err.name", "Name must be between 1 and 12 characters.", "Ad 1 ile 12 karakter arasında olmalıdır.");
        put("staff.dlg.dismiss.title", "Confirm Dismissal", "İşten Çıkarmayı Onayla");
        put("staff.dlg.dismiss.body", "Dismiss %s (%s) from the team?", "%s (%s) ekipten çıkarılsın mı?");

        // Reports
        put("rep.select", "Select Day:", "Gün Seç:");
        put("rep.empty", "No daily reports yet. Open the store to complete Day 1.",
                "Henüz günlük rapor yok. 1. günü tamamlamak için mağazayı açın.");
        put("rep.title", "Daily Report   /   Day %d of %d", "Günlük Rapor   /   %d. Gün / %d");
        put("rep.headline", "Day %d Headline:  %s", "%d. Gün Başlığı:  %s");
        put("rep.visitors", "VISITORS", "ZİYARETÇİ");
        put("rep.buyers", "%d buyers", "%d alıcı");
        put("rep.units", "UNITS SOLD", "SATILAN ADET");
        put("rep.disc", "%d discounted visits", "%d indirimli satış");
        put("rep.sat", "SATISFACTION", "MEMNUNİYET");
        put("rep.qbonus", "Queue bonus +5", "Kuyruk bonusu +5");
        put("rep.qleft", "%d left queue", "%d kuyruktan ayrıldı");
        put("rep.clean", "CLEANLINESS", "TEMİZLİK");
        put("rep.clean.sub", "Store condition", "Mağaza durumu");
        put("rep.comp", "COMPLAINTS", "ŞİKÂYETLER");
        put("rep.comp.sub", "Stock: %d  •  Price: %d", "Stok: %d  •  Fiyat: %d");
        put("rep.pnl", "Profit & Loss", "Kâr & Zarar");
        put("rep.cf", "Cash Flow", "Nakit Akışı");
        put("rep.l.rev", "Sales revenue", "Satış geliri");
        put("rep.l.cogs", "Cost of goods sold", "Satılan malın maliyeti");
        put("rep.l.waste", "Expired stock", "Süresi dolan stok");
        put("rep.l.wages", "Staff wages", "Personel maaşları");
        put("rep.l.fixed", "Rent and electricity", "Kira ve elektrik");
        put("rep.l.net", "NET PROFIT / LOSS", "NET KÂR / ZARAR");
        put("rep.l.open", "Opening cash", "Açılış kasası");
        put("rep.l.purch", "Stock purchases today", "Bugünkü stok alımı");
        put("rep.l.wf", "Wages and fixed costs", "Maaşlar ve sabit gider");
        put("rep.l.close", "CLOSING CASH", "KAPANIŞ KASASI");
        put("rep.reviews", "Customer Reviews", "Müşteri Yorumları");
        put("rep.reviews.none", "No customer reviews recorded today.", "Bugün müşteri yorumu oluşmadı.");
        put("rep.expiry", "Expiry Alerts (Next 2 Days)", "SKT Uyarıları (Sonraki 2 Gün)");
        put("rep.expiry.none", "No stock expires in the next two days.",
                "Önümüzdeki iki günde son günü olan stok yok.");
        put("rep.raw", "Show original formatted text (Printable.format())",
                "Orijinal biçimlendirilmiş metni göster (Printable.format())");
        put("rep.next", "Continue to Day %d", "%d. Güne Devam Et");
        put("rep.viewsum", "View Weekly Summary", "Haftalık Özeti Gör");

        // Summary
        put("sum.title", "Weekly Summary - Seven Days Market", "Haftalık Özet - Yedi Gün Market");
        put("sum.kicker", "WEEKLY SUMMARY  •  7 DAYS COMPLETE", "HAFTALIK ÖZET  •  7 GÜN TAMAMLANDI");
        put("sum.cash", "FINAL CASH", "SON KASA");
        put("sum.cash.sub", "Started at 20,000 TL", "Başlangıç: 20.000 TL");
        put("sum.profit", "NET PROFIT", "NET KÂR");
        put("sum.profit.sub", "After costs & waste", "Gider ve zayiat sonrası");
        put("sum.sales", "TOTAL SALES", "TOPLAM SATIŞ");
        put("sum.sales.sub", "7 days revenue", "7 günlük gelir");
        put("sum.waste", "TOTAL WASTE", "TOPLAM ZAYİAT");
        put("sum.waste.sub", "Expired inventory", "Bozulan stok");
        put("sum.breakdown", "Daily Breakdown", "Günlük Döküm");
        put("sum.col.day", "Day", "Gün");
        put("sum.col.sales", "Sales", "Satış");
        put("sum.col.waste", "Waste", "Zayiat");
        put("sum.col.profit", "Net Profit", "Net Kâr");
        put("sum.col.cash", "Cash", "Kasa");
        put("sum.btn.reports", "Inspect Daily Reports", "Raporları İncele");
        put("sum.btn.close", "Close", "Kapat");
        put("sum.btn.playagain", "Play Again", "Tekrar Oyna");
        put("sum.needone", "Complete at least one day to view the summary.",
                "Özeti görmek için en az bir günü tamamlayın.");

        // Dialogs & Simulation overlay
        put("dlg.exit.title", "Exit", "Çıkış");
        put("dlg.exit.body", "Quit without saving?", "Kaydetmeden çıkılsın mı?");
        put("dlg.new.title", "New Game", "Yeni Oyun");
        put("dlg.new.body", "Start a fresh seven-day market simulation?",
                "Yeni bir 7 günlük market simülasyonu başlatılsın mı?");
        put("dlg.new.sub", "You start with 20,000 TL and 18 units of each product.",
                "20.000 TL ve her üründen 18 adet ile başlarsınız.");
        put("dlg.new.seed", "Optional random seed (leave blank for random):",
                "İsteğe bağlı seed (rastgele için boş bırakın):");
        put("dlg.new.badseed", "Seed must be a whole number (e.g., 203). Starting with a random game.",
                "Seed tam sayı olmalıdır (ör. 203). Rastgele oyun başlatılıyor.");
        put("dlg.new.badseed.t", "Invalid Seed", "Geçersiz Seed");

        put("sim.title", "Day %d Trading", "%d. Gün Satışı");
        put("sim.step1", "Opening store doors...", "Mağaza kapıları açılıyor...");
        put("sim.step2", "Serving customers at checkout...", "Müşteriler kasada ağırlanıyor...");
        put("sim.step3", "Checking expiry dates & closing register...", "SKT kontrolü yapılıyor ve kasa kapatılıyor...");

        // ---- Products ----
        TR_PRODUCTS.put("Water", "Su");
        TR_PRODUCTS.put("Cola", "Kola");
        TR_PRODUCTS.put("Fruit juice", "Meyve suyu");
        TR_PRODUCTS.put("Milk", "Süt");
        TR_PRODUCTS.put("Yogurt", "Yoğurt");
        TR_PRODUCTS.put("Cheese", "Peynir");
        TR_PRODUCTS.put("Bread", "Ekmek");
        TR_PRODUCTS.put("Eggs", "Yumurta");
        TR_PRODUCTS.put("Pasta", "Makarna");
        TR_PRODUCTS.put("Rice", "Pirinç");
        TR_PRODUCTS.put("Chips", "Cips");
        TR_PRODUCTS.put("Chocolate", "Çikolata");
        TR_PRODUCTS.put("Biscuits", "Bisküvi");
        TR_PRODUCTS.put("Apple", "Elma");
        TR_PRODUCTS.put("Banana", "Muz");
        TR_PRODUCTS.put("Ice cream", "Dondurma");

        // ---- Categories ----
        TR_CATEGORIES.put("Drinks", "İçecekler");
        TR_CATEGORIES.put("Dairy", "Süt Ürünleri");
        TR_CATEGORIES.put("Staples", "Temel Gıda");
        TR_CATEGORIES.put("Snacks", "Atıştırmalık");
        TR_CATEGORIES.put("Fruit", "Meyve");
        TR_CATEGORIES.put("Frozen food", "Dondurulmuş");

        // ---- Roles ----
        TR_ROLES.put("Cashier", "Kasiyer");
        TR_ROLES.put("Cleaner", "Temizlikçi");

        // ---- Headlines & Details ----
        TR_HEADLINES.put("Heatwave hits town", "Şehirde sıcak hava dalgası");
        TR_DETAILS.put("It is 40 degrees outside. Shoppers are looking for cold drinks.",
                "Dışarıda 40 derece sıcaklık var. Müşteriler soğuk içecek arıyor.");

        TR_HEADLINES.put("Derby night", "Derbi gecesi");
        TR_DETAILS.put("Fans are stocking up on chips and chocolate for the match.",
                "Taraftarlar maç için cips ve çikolata stokluyor.");

        TR_HEADLINES.put("Seafront fun run", "Sahilde halk koşusu");
        TR_DETAILS.put("The fruit stand near the finish line closed early.",
                "Bitiş çizgisi yakınındaki meyve standı erken kapandı.");

        TR_HEADLINES.put("Neighborhood breakfast", "Mahalle kahvaltısı");
        TR_DETAILS.put("Neighbors are setting a long table. Milk and cheese are in demand.",
                "Komşular uzun bir sofra kuruyor. Süt ve peynire yoğun talep var.");

        TR_HEADLINES.put("Street festival opens", "Sokak festivali başladı");
        TR_DETAILS.put("The route to the concert passes right by the store.",
                "Konser güzergâhı tam marketin önünden geçiyor.");

        TR_HEADLINES.put("Heavy rain warning", "Şiddetli yağmur uyarısı");
        TR_DETAILS.put("The bus stops are empty. Most residents are staying home.",
                "Otobüs durakları boş. Mahalleli evinde kalıyor.");

        TR_HEADLINES.put("Payday arrives", "Maaş günü geldi");
        TR_DETAILS.put("Shoppers have more money to spend this morning.",
                "Müşterilerin bu sabah harcayacak daha fazla bütçesi var.");

        TR_HEADLINES.put("End-of-month savings", "Ay sonu tasarrufu");
        TR_DETAILS.put("Households are trimming their shopping lists.",
                "Haneler alışveriş listelerini kısıyor.");

        TR_HEADLINES.put("Wholesale clearance sale", "Toptancıda indirim kampanyası");
        TR_DETAILS.put("The supplier is clearing space. New orders cost less today.",
                "Tedarikçi depo boşaltıyor. Bugünkü yeni siparişler daha ucuz.");

        TR_HEADLINES.put("Delivery fees rise", "Teslimat ücretleri arttı");
        TR_DETAILS.put("The higher rates apply only to orders placed today.",
                "Yüksek fiyatlar yalnızca bugün verilen siparişlere uygulanır.");

        // ---- Customer Reviews ----
        TR_REVIEWS.put("Some items on my list were out of stock.",
                "Listemdeki bazı ürünler stokta yoktu.");
        TR_REVIEWS.put("I put a few things back after seeing the prices.",
                "Fiyatları görünce birkaç ürünü rafa geri bıraktım.");
        TR_REVIEWS.put("Glad I caught today's sale!",
                "Bugünkü indirimi yakaladığım için çok sevindim!");
        TR_REVIEWS.put("I found everything on my list.",
                "Listemdeki her şeyi buldum.");
        TR_REVIEWS.put("No wait at checkout. Great service!",
                "Kasada hiç beklemedim. Harika hizmet!");
        TR_REVIEWS.put("There was a short line, but it moved quickly.",
                "Kısa bir sıra vardı ama hızlı ilerledi.");
        TR_REVIEWS.put("I had to wait a while at checkout.",
                "Kasada bir süre beklemek zorunda kaldım.");
        TR_REVIEWS.put("The line was too long. I left without buying anything.",
                "Sıra çok uzundu. Hiçbir şey almadan çıktım.");

        // ---- Endings ----
        TR_ENDINGS.put("BANKRUPTCY - The store has closed.",
                "İFLAS - Market kapandı.");
        TR_ENDINGS.put("TOUGH WEEK - You finished below your starting balance.",
                "ZOR HAFTA - Başlangıç sermayesinin altında bitirdiniz.");
        TR_ENDINGS.put("LOCAL SHOPKEEPER - You kept your starting capital intact.",
                "MAHALLE ESNAFI - Başlangıç sermayenizi korudunuz.");
        TR_ENDINGS.put("SUCCESSFUL ENTREPRENEUR - A second store is within reach.",
                "BAŞARILI GİRİŞİMCİ - İkinci şube çok yakın.");
        TR_ENDINGS.put("MARKET LEADER - Your store is a neighborhood favorite.",
                "PAZAR LİDERİ - Marketiniz mahallenin gözdesi.");
        TR_ENDINGS.put("RETAIL TYCOON - You are ready to open a chain of stores.",
                "PERAKENDE DEVİ - Bir market zinciri açmaya hazırsınız.");
    }

    private I18n() {
    }

    private static void put(String key, String en, String tr) {
        EN_UI.put(key, en);
        TR_UI.put(key, tr);
    }

    public static Lang getLang() {
        return current;
    }

    public static boolean isTurkish() {
        return current == Lang.TR;
    }

    public static void setLang(Lang lang) {
        if (lang == null || lang == current) return;
        current = lang;
        for (Runnable r : new ArrayList<>(LISTENERS)) {
            r.run();
        }
    }

    public static void addListener(Runnable listener) {
        LISTENERS.add(listener);
    }

    public static String t(String key) {
        if (current == Lang.TR) {
            return TR_UI.getOrDefault(key, EN_UI.getOrDefault(key, key));
        }
        return EN_UI.getOrDefault(key, key);
    }

    public static String tf(String key, Object... args) {
        return String.format(t(key), args);
    }

    public static String product(String englishName) {
        return current == Lang.TR ? TR_PRODUCTS.getOrDefault(englishName, englishName) : englishName;
    }

    public static String category(String englishCategory) {
        return current == Lang.TR ? TR_CATEGORIES.getOrDefault(englishCategory, englishCategory) : englishCategory;
    }

    public static String role(String englishRole) {
        return current == Lang.TR ? TR_ROLES.getOrDefault(englishRole, englishRole) : englishRole;
    }

    public static String headline(String englishHeadline) {
        return current == Lang.TR ? TR_HEADLINES.getOrDefault(englishHeadline, englishHeadline) : englishHeadline;
    }

    public static String detail(String englishDetail) {
        return current == Lang.TR ? TR_DETAILS.getOrDefault(englishDetail, englishDetail) : englishDetail;
    }

    public static String effectText(DailyEvent event) {
        if (current != Lang.TR) return event.effectText();
        long percent = Math.round((event.getFactor() - 1) * 100);
        String sign = percent > 0 ? "+%" : "%";
        String target = event.getTarget();
        if (target.startsWith("Demand for ")) {
            String cat = target.substring("Demand for ".length());
            target = category(cat) + " talebi";
        } else if (target.equals("Visitor count")) {
            target = "Ziyaretçi sayısı";
        } else if (target.equals("Customer budgets")) {
            target = "Müşteri bütçesi";
        } else if (target.equals("Wholesale prices")) {
            target = "Toptan fiyatlar";
        }
        return target + " " + sign + percent;
    }

    public static String reviewMessage(String englishMessage) {
        return current == Lang.TR ? TR_REVIEWS.getOrDefault(englishMessage, englishMessage) : englishMessage;
    }

    public static String ending(String englishEnding) {
        return current == Lang.TR ? TR_ENDINGS.getOrDefault(englishEnding, englishEnding) : englishEnding;
    }

    public static String formatExpiryWarnings(String raw) {
        String cleaned = raw == null ? "" : raw;
        if (cleaned.startsWith("EXPIRY ALERTS")) {
            int nl = cleaned.indexOf('\n');
            if (nl >= 0) cleaned = cleaned.substring(nl + 1);
        }
        cleaned = cleaned.stripTrailing();
        if (cleaned.isBlank() || cleaned.contains("No stock expires")) {
            return t("rep.expiry.none");
        }
        if (current != Lang.TR) {
            return cleaned;
        }
        // Translate lines like "  Day 5   Milk              2 units"
        StringBuilder sb = new StringBuilder();
        for (String line : cleaned.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("Day ")) {
                int firstSpace = trimmed.indexOf(' ', 4);
                if (firstSpace > 4) {
                    String dayNum = trimmed.substring(4, firstSpace);
                    String rest = trimmed.substring(firstSpace).trim();
                    int unitsIdx = rest.lastIndexOf(" units");
                    if (unitsIdx > 0) {
                        String beforeUnits = rest.substring(0, unitsIdx).trim();
                        int qtySpace = beforeUnits.lastIndexOf(' ');
                        if (qtySpace > 0) {
                            String prodEn = beforeUnits.substring(0, qtySpace).trim();
                            String qty = beforeUnits.substring(qtySpace + 1).trim();
                            sb.append(String.format("  %s. Gün   %-14s %4s adet%n", dayNum, product(prodEn), qty));
                            continue;
                        }
                    }
                }
            }
            sb.append(line).append('\n');
        }
        return sb.toString().stripTrailing();
    }
}
