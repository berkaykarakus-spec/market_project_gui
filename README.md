<p align="center">
  <img src="assets/banner.svg" alt="Seven Days Market Banner" width="100%"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-OOP%20Architecture-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java OOP"/>
  <img src="https://img.shields.io/badge/GUI-Animated%20Swing-10B981?style=for-the-badge" alt="Java Swing"/>
  <img src="https://img.shields.io/badge/i18n-EN%20%7C%20TR%20Live-8B5CF6?style=for-the-badge" alt="Bilingual EN/TR"/>
  <img src="https://img.shields.io/badge/Course-CEN203%20OOP-0EA5E9?style=for-the-badge" alt="CEN203 OOP"/>
</p>

Run a neighborhood supermarket for **7 days** starting with **20,000 TL** and **18 units** of every product. Read the morning newspaper, balance prices & discounts, manage shelf-life expiry, hire cashiers and cleaners, and maximize your closing cash!

Includes both the **original Console Edition** and a **modern animated Java Swing GUI** with instant **English / Turkish** switching.

---

## 🖥️ Dashboard Preview

<p align="center">
  <img src="assets/dashboard-preview.svg" alt="Seven Days Market Swing Dashboard Preview" width="96%"/>
</p>

---

## ✨ What Makes It Cool

- **16 Products, 6 Categories:** Drinks, Dairy, Staples, Snacks, Fruit, and Frozen food — each with its own wholesale cost, reference price, and **shelf life** (`Bread`: 1 day, `Milk`: 3 days, `Rice`: 30 days).
- **Dynamic Newspaper Events:** Polymorphic `DailyEvent` subclasses (`DemandEvent`, `TrafficEvent`, `BudgetEvent`, `SupplyEvent`) reshape each day's market conditions.
- **Staff Simulation:** Hire or dismiss `Cashier` (**600 TL/day**, cuts queue loss by 10% each — 4 cashiers serve 100%) and `Cleaner` (**400 TL/day**, +20 cleanliness points).
- **Live Bilingual UI (`I18n.java`):** Switch between English and Turkish on the fly without touching any domain class.
- **Animated Swing Experience:** Elevation cards, smooth hover/tab transitions (`Animator.java`), `DaySimulationOverlay`, and interactive `WeeklyChartPanel`.
- **6 Distinct Endings:** From *Bankruptcy* (`≤ 0 TL`) all the way up to *Retail Tycoon* (`≥ 45,000 TL`).

---

## 🏗️ Package Architecture

```mermaid
flowchart TB
    GUI["gui/\nMarketGuiApp · I18n · Theme\nOverview · Stock · Staff · Reports"] --> GAME["game/\nGameEngine · Ledger · DailyReport\nEndingCalculator · Printable"]
    GAME --> STOCK["stock/\nProductCatalog · Inventory\nStockBatch · Expirable"]
    GAME --> STAFF["staff/\nEmployee · Payable\nCashier · Cleaner · StaffManager"]
    GAME --> NEWS["news/\nDailyEvent · EventDeck\nNewspaper · ReviewGenerator"]
    GAME --> CUST["customer/\nCheckout · Customer\nShoppingCart · SaleResult"]
```

### Inside the Code

<table>
  <tr>
    <td width="50%" align="center">
      <b>7-Day Game Engine Loop</b><br/>
      <img src="assets/code-engine.svg" alt="GameEngine.java simulation loop" width="100%"/>
    </td>
    <td width="50%" align="center">
      <b>Ending Tiers &amp; Polymorphism</b><br/>
      <img src="assets/code-oop.svg" alt="EndingCalculator and StaffManager" width="100%"/>
    </td>
  </tr>
</table>

---

## 🏆 Endings Table

| Final Cash | Ending Title |
| :--- | :--- |
| `≤ 0 TL` | **BANKRUPTCY** — The store has closed. |
| `< 20,000 TL` | **TOUGH WEEK** — Finished below starting capital. |
| `20,000 – 29,999 TL` | **LOCAL SHOPKEEPER** — Kept your starting capital intact. |
| `30,000 – 39,999 TL` | **SUCCESSFUL ENTREPRENEUR** — A second store is within reach. |
| `40,000 – 44,999 TL` | **MARKET LEADER** — Your store is a neighborhood favorite. |
| `≥ 45,000 TL` | **RETAIL TYCOON** — Ready to open a chain of stores. |

---

## 🛠️ Run It Locally

### Swing GUI (Windows)
```bat
cd Group3_market_OOPproject
run-gui.bat
```

### Or directly with `java`
```bash
cd Group3_market_OOPproject
java -cp out/production/market market.gui.MarketGuiApp   # GUI Edition
java -cp out/production/market market.game.Main          # Console Edition
```

> 📄 **Project Report:** See [`Group3_market_OOPproject_report.pdf`](Group3_market_OOPproject_report.pdf) for full OOP documentation and design notes.
