# Smart Calculator System (GUI) — প্রজেক্ট গাইড (বাংলা)

Java Programming (28541) প্রজেক্ট, Group A। Java Swing দিয়ে বানানো
Graphic UI, আসল স্মার্ট calculator-এর মতো window (430×640, size fixed),
উপরে Calculator, Converter আর History নামে তিনটা tab।
Converter tab-এর ভেতরে আবার দুইটা sub-tab: Unit Converter আর
Number System, যাতে পরে আরো converter যোগ করা যায়।
ম্যামের requirement অনুযায়ী ৬টা class।

## কীভাবে চালাবে

সব `.java` ফাইল একই ফোল্ডারে রেখে terminal-এ:

```
javac Main.java Calculator.java BasicOperations.java ScientificOperations.java History.java UnitConverter.java
java Main
```

VS Code-এ `Main.java` খুলে Run চাপলেই window খুলবে
(Extension Pack for Java লাগবে)।

## Window-তে কী কী আছে

- **Calculator tab:** স্মার্ট calculator-এর মতো display। বড় লাইনে
  পুরো হিসাবটা লেখা হয় (20, তারপর 20 +, তারপর 20 + 30), নিচে
  হালকা রঙে ফলাফলের preview দেখায় (= 50)। মাঝখানে আবার + চাপলেও
  আগের সংখ্যাগুলো মুছে যায় না, পুরো chain-টাই থাকে
  (1 + 2 + 3 + 4 + 5)। শুধু = চাপলেই হিসাবটা মুছে গিয়ে
  ফলাফলটাই বড় লাইনে উঠে আসে। বাটন: সংখ্যা 0–9, 00, দশমিক, +, −, *, /, =,
  C, ⌫, ±, π, e, Ans (শেষ ফলাফল ফিরিয়ে আনে), Dark (dark mode)
- **Scientific বাটন:** %, x! (factorial), 1/x, x², √, x^y, log, ln,
  sin, cos, tan
- **Converter tab:** ভেতরে দুইটা sub-tab। Unit Converter sub-tab-এ
  dropdown থেকে Celsius to Fahrenheit, Meter to Kilometer, KG to
  Gram বাছাই করে কমলা Convert বাটন। Number System sub-tab-এ
  dropdown দিয়ে input-এর ধরন বাছাই করা যায় (Decimal, Binary,
  Octal, Hexadecimal), আর result-এ চারটা system-এই সংখ্যাটা
  আলাদা লাইনে দেখায়। পরে আরো converter এখানে sub-tab হিসেবে যোগ করা যাবে।
  Dark mode চালু করলে এই page-গুলোও dark হয়
- **History tab:** প্রতিটা হিসাব নম্বরসহ বড় লেখায় জমা হয়
  (বাটনের মতোই Arial bold font), নিচে Clear History
- **Keyboard support:** কিবোর্ডের সংখ্যা, +, −, *, /, Enter (=),
  Esc (C), Backspace দিয়েও calculator চলে

ব্যবহার: সংখ্যা চাপো, operator চাপো, আবার সংখ্যা, তারপর =।
Scientific বাটন display-র সংখ্যার উপর সঙ্গে সঙ্গে কাজ করে।
যেমন 30 চেপে sin চাপলেই 0.5। কোণ degree-তে।

## প্রতিটা class কী করে

### 1. Main.java
সবচেয়ে ছোট class। `main()` method শুধু Calculator-এর object বানিয়ে
window-টা দেখায় (`setVisible(true)`)। `SwingUtilities.invokeLater()`
দিয়ে window খোলা হয়, কারণ Swing-এর নিয়ম হলো window তৈরি করতে হয়
Event Dispatch Thread-এ।

### 2. Calculator.java
সবচেয়ে বড় class, দুইটা কাজ করে:
- **Window বানানো:** `JFrame` extend করে, উপরে `JTabbedPane` দিয়ে
  Calculator, Converter আর History নামে তিনটা tab বসায়। Converter
  tab-এর ভেতরে আরেকটা `JTabbedPane` দিয়ে Unit Converter আর Number
  System sub-tab থাকে। প্রতিটা panel আলাদা method-এ বানানো
  (`buildCalculatorPanel()`, `buildConverterPanel()`,
  `buildUnitPanel()`, `buildNumberPanel()`, `buildHistoryPanel()`)। Calculator tab-এ
  expression line (`JLabel`), display (`JTextField`) আর বাটনের panel
  (`GridLayout` 7 সারি × 5 কলাম)। Window-র size 430×640 fixed
  (`setResizable(false)`)। বাটনের নামগুলো একটা array-তে রেখে loop
  দিয়ে সব বাটন বানানো হয়, তাই একই কোড ৩৫ বার লিখতে হয়নি।
- **Dark mode:** `applyTheme()` method সব panel আর বাটনের রং বদলে
  দেয়; operator আর = বাটন সবসময় কমলা থাকে।
- **Keyboard:** `setupKeyboard()` কিবোর্ডের key-গুলোকে বাটনের
  label-এর সঙ্গে জুড়ে দেয়, তাই key চাপলেও একই handleButton() চলে।
- **Unit Converter sub-tab:** unit conversion-এ `JComboBox` (dropdown) থেকে
  বাছাই করা হয়; number system-এ Java-র তৈরি
  `Integer.toBinaryString()`, `toOctalString()`, `toHexString()`
  method ব্যবহার হয়।
- **হিসাব পরিচালনা:** প্রতিটা বাটনে `addActionListener` লাগানো আছে।
  বাটনে click হলে `handleButton(label)` চলে, label দেখে বোঝে কোন
  বাটন চাপা হয়েছে। নিজে হিসাব না করে BasicOperations,
  ScientificOperations, UnitConverter-এর method call করে, ফলাফল
  display-তে দেখায় আর History-তে জমা দেয়।

মনে রাখার মতো state: `firstNumber` (প্রথম সংখ্যা), `operator` (চাপা
operator), `startNewNumber` (পরের অঙ্ক চাপলে display নতুন করে শুরু
হবে কিনা)। যেমন 10 + 5 = চাপলে: 10 লেখা হয়, + চাপলে firstNumber=10
আর operator="+" জমা থাকে, 5 লেখা হয়, = চাপলে basic.add(10, 5) চলে।

### 3. BasicOperations.java
`add()`, `subtract()`, `multiply()`, `divide()`। শূন্য দিয়ে ভাগ
চাইলে exception throw করে, Calculator সেটা ধরে display-তে Error দেখায়।

### 4. ScientificOperations.java
`square()`, `squareRoot()`, `power()`, `sin()`, `cos()`, `tan()`,
আর বাড়তি `percent()`, `factorial()`, `log()`, `ln()`, `reciprocal()`।
Java-র `Math` class ব্যবহার করে। কোণ degree-তে নিয়ে
`Math.toRadians()` দিয়ে radian-এ বদলায়। Factorial loop দিয়ে হয়:
5! মানে 1 থেকে 5 পর্যন্ত সব সংখ্যার গুণফল।

### 5. History.java
সব হিসাব `ArrayList<String>`-এ রাখে। `addRecord()` যোগ করে,
`getRecords()` GUI-কে তালিকা দেয় দেখানোর জন্য,
`showHistory()` console-এ দেখায়, `clearHistory()` সব মুছে ফেলে।

### 6. UnitConverter.java
`celsiusToFahrenheit()` F = (C × 9/5) + 32, `meterToKilometer()`
1000 দিয়ে ভাগ, `kgToGram()` 1000 দিয়ে গুণ।

## ম্যাম জিজ্ঞেস করতে পারেন এমন প্রশ্ন

- **Swing কী?** Java-র ভেতরে থাকা GUI library, window, বাটন, লেখার
  বাক্স বানাতে ব্যবহার হয়। আলাদা setup লাগে না।
- **JFrame কী?** Window-টাই। Calculator class JFrame extend করেছে,
  তাই Calculator নিজেই একটা window।
- **Layout manager কেন?** BorderLayout জিনিসগুলোকে উপরে/নিচে বসায়,
  GridLayout বাটনগুলোকে সারি-কলামে সাজায়।
- **JTabbedPane কী?** উপরে tab বসায়; Calculator, Converter, History
  tab-এ ক্লিক করলে সেই tab-এর panel দেখায়। Converter tab-এর
  ভেতরেও আরেকটা JTabbedPane আছে sub-tab-এর জন্য।
- **Display কীভাবে কাজ করে?** বড় লাইনে পুরো expression লেখা হয়
  (20 + 30), নিচে হালকা preview-তে ফলাফল (= 50)। = চাপলে
  expression মুছে ফলাফল বড় লাইনে ওঠে। refreshDisplay() method
  প্রতিবার display আবার আঁকে।
- **Ans বাটন কী করে?** শেষ হিসাবের ফলাফল মনে রেখে ফিরিয়ে আনে।
- **Dark mode কীভাবে হয়?** applyTheme() সব component-এর background
  আর লেখার রং বদলে দেয়।
- **Number conversion কীভাবে হয়?** Integer.parseInt(text, base)
  যেকোনো base-এর (2, 8, 10, 16) লেখা পড়ে decimal মান বের করে,
  তারপর toBinaryString(), toOctalString(), toHexString() দিয়ে
  বাকি system-গুলোতে লেখা হয়।
- **ActionListener কী?** বাটনে click হলে কোন কোড চলবে সেটা বলে দেয়।
  এখানে প্রতিটা বাটন নিজের নামসহ handleButton() call করে।
- **বাটন array আর loop দিয়ে কেন?** ৩০টা বাটনের জন্য একই কোড ৩০ বার
  না লিখে একবার লিখলেই হয়, কোড ছোট থাকে।
- **firstNumber আর operator কেন জমা রাখা হয়?** + চাপার পর দ্বিতীয়
  সংখ্যা লেখা পর্যন্ত প্রথম সংখ্যা আর operator মনে রাখতে হয়,
  = চাপলেই হিসাব হয়।
- **double কেন?** দশমিক ফলাফলের জন্য, যেমন 10/3 = 3.3333।
- **ArrayList কেন?** কয়টা হিসাব হবে আগে জানা নেই, ArrayList নিজে
  বড় হতে পারে।
- **try-catch কেন?** শূন্য দিয়ে ভাগ বা ঋণাত্মক সংখ্যার square root-এ
  প্রোগ্রাম crash না করে Error দেখায়।
- **sin/cos-এ radian কেন?** Math class radian-এ কাজ করে, আমরা
  degree ব্যবহার করি বলে convert করা হয়।

## টিমের মধ্যে ভাগ (৫ জন)

1. Main + window-র পরিচিতি
2. Calculator-এর GUI অংশ (layout, বাটন)
3. Calculator-এর হিসাবের logic (handleButton, state)
4. BasicOperations + ScientificOperations
5. History + UnitConverter + Conclusion

ম্যাম যেকোনো জনকে যেকোনো অংশ ধরতে পারেন, তাই সবাইকে পুরোটা বুঝতে হবে।
