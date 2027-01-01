# Smart Calculator System (GUI) — প্রজেক্ট গাইড (বাংলা)

Java Programming (28541) প্রজেক্ট, Group A। Java Swing দিয়ে বানানো
Graphic UI, আসল calculator-এর মতো window (430×580, size fixed),
উপরে Calculator আর History নামে দুইটা tab।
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

- উপরে **display**: সংখ্যা আর ফলাফল দেখায়
- মাঝখানে **বাটন**: সংখ্যা 0–9, দশমিক, +, −, *, /, =, C (সব মুছা),
  ⌫ (শেষ অঙ্ক মুছা), ± (চিহ্ন বদল), π
- উপরের সারিতে **scientific বাটন**: x², √, x^y, sin, cos, tan
- ডানদিকের কলামে **unit converter বাটন**: °C→°F, m→km, kg→g
- উপরে **tab bar**: Calculator tab-এ calculator, History tab-এ
  ক্লিক করলে প্রতিটা হিসাব নম্বরসহ দেখা যায়, নিচে Clear History বাটন

ব্যবহার: সংখ্যা চাপো, operator চাপো, আবার সংখ্যা, তারপর =।
Scientific আর converter বাটন display-র সংখ্যার উপর সঙ্গে সঙ্গে কাজ করে।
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
  Calculator আর History নামে দুইটা tab বসায়। Calculator tab-এ
  `BorderLayout` দিয়ে উপরে display (`JTextField`), নিচে বাটনের panel
  (`GridLayout` 6 সারি × 5 কলাম); History tab-এ history বাক্স
  (`JTextArea`) আর Clear History বাটন। Window-র size 430×580 fixed
  (`setResizable(false)`), operator আর = বাটন কমলা, বাকি special
  বাটন হালকা ধূসর, সংখ্যার বাটন সাদা। বাটনের নামগুলো একটা array-তে
  রেখে loop দিয়ে সব বাটন বানানো হয়, তাই একই কোড ৩০ বার লিখতে হয়নি।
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
`square()`, `squareRoot()`, `power()`, `sin()`, `cos()`, `tan()`।
Java-র `Math` class ব্যবহার করে। কোণ degree-তে নিয়ে
`Math.toRadians()` দিয়ে radian-এ বদলায়।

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
- **JTabbedPane কী?** উপরে tab বসায়; Calculator tab-এ ক্লিক করলে
  calculator, History tab-এ ক্লিক করলে history দেখায়।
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
