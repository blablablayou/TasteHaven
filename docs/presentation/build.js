const path = require("path");
const pptxgen = require("pptxgenjs");
const React = require("react");
const ReactDOMServer = require("react-dom/server");
const sharp = require("sharp");
const fa = require("react-icons/fa");
const { applyTheme } = require(process.argv[2]);

const SHOTS = "C:/Users/Onoda/Desktop/OOP/TasteHaven/docs/screenshots/";
const OUT = "C:/Users/Onoda/Desktop/OOP/TasteHaven/docs/TasteHaven-Presentation.pptx";
const LOGO = path.join(__dirname, "logo.png");

const THEME = {
  name: "TasteHaven",
  headFontFace: "Calibri",
  bodyFontFace: "Calibri",
  colors: {
    dk1: "1F1D1A", lt1: "FFFFFF", dk2: "2A2724", lt2: "F7F6F3",
    accent1: "E9A83B", accent2: "3E6B4B", accent3: "B3261E",
    accent4: "6A645B", accent5: "8A5A00", accent6: "D8D2C8",
    hlink: "3E6B4B", folHlink: "6A645B",
  },
};
const HEX = { line: "E7E3DB", shadow: "000000" };

async function icon(Comp, color, size = 256) {
  const svg = ReactDOMServer.renderToStaticMarkup(React.createElement(Comp, { color: "#" + color, size: String(size) }));
  const buf = await sharp(Buffer.from(svg)).png().toBuffer();
  return "image/png;base64," + buf.toString("base64");
}

(async () => {
  const pres = new pptxgen();
  pres.layout = "LAYOUT_16x9"; // 10 x 5.625
  pres.title = "TasteHaven";
  pres.theme = { headFontFace: THEME.headFontFace, bodyFontFace: THEME.bodyFontFace };
  const C = pres.SchemeColor;

  pres.defineSlideMaster({
    title: "Dark",
    background: { color: C.text2 },
    objects: [
      { placeholder: { options: { name: "title", type: "title", x: 0.7, y: 2.05, w: 8.6, h: 0.9,
        fontSize: 48, bold: true, color: C.background1, valign: "middle", align: "left", margin: 0 }, text: "" } },
      { placeholder: { options: { name: "body", type: "body", x: 0.7, y: 2.95, w: 8.6, h: 0.6,
        fontSize: 20, color: C.accent6, valign: "top", margin: 0 }, text: "" } },
    ],
  });
  pres.defineSlideMaster({
    title: "Content",
    background: { color: C.background1 },
    margin: [0.5, 0.5, 0.5, 0.5],
    objects: [
      { placeholder: { options: { name: "title", type: "title", x: 0.5, y: 0.3, w: 9, h: 0.7,
        fontSize: 32, bold: true, color: C.text1, valign: "middle", align: "left", margin: 0 }, text: "" } },
      { text: { text: "TasteHaven", options: { x: 0.5, y: 5.2, w: 3, h: 0.3, fontSize: 10, color: C.accent4, margin: 0 } } },
    ],
    slideNumber: { x: 9.0, y: 5.2, w: 0.5, h: 0.3, fontSize: 10, color: C.accent4, align: "right" },
  });

  const card = (slide, x, y, w, h, name, fill = C.background2) =>
    slide.addShape(pres.shapes.ROUNDED_RECTANGLE, { x, y, w, h, rectRadius: 0.08, fill: { color: fill },
      line: { color: fill }, objectName: name });
  const shot = (slide, file, x, y, w, alt, name) => {
    const ratio = { "3-login.png": 373 / 306, "6-receipt.png": 614 / 428 }[file] || 783 / 1306;
    slide.addImage({ path: SHOTS + file, x, y, w, h: w * ratio, altText: alt, objectName: name,
      shadow: { type: "outer", color: HEX.shadow, opacity: 0.18, blur: 8, offset: 2, angle: 90 } });
  };
  const num = (slide, n, x, y, name) => {
    slide.addShape(pres.shapes.OVAL, { x, y, w: 0.38, h: 0.38, fill: { color: C.accent1 }, line: { color: C.accent1 }, objectName: name + " circle" });
    slide.addText(String(n), { x, y, w: 0.38, h: 0.38, fontSize: 14, bold: true, color: C.text1, align: "center",
      valign: "middle", margin: 0, isTextBox: true, objectName: name + " number" });
  };

  // 1 ── Title
  pres.addSection({ title: "Intro" });
  let s = pres.addSlide({ masterName: "Dark", sectionTitle: "Intro" });
  s.addImage({ path: LOGO, x: 0.7, y: 0.9, w: 0.95, h: 0.95, altText: "TasteHaven logo: a bowl of rice in a mango circle", objectName: "Logo" });
  s.addText("TasteHaven", { placeholder: "title" });
  s.addText("Restaurant Ordering and Billing System", { placeholder: "body" });
  s.addText("Java Swing  ·  Object-Oriented Programming  ·  In-memory mock database",
    { x: 0.7, y: 4.6, w: 8.6, h: 0.4, fontSize: 14, color: C.accent1, margin: 0, isTextBox: true, objectName: "Tech line" });
  s.addNotes("Magandang araw. Ito ang TasteHaven, isang ordering at billing system para sa isang Filipino restaurant. Gawa ito sa pure Java Swing, walang SQL: lahat ng data ay nasa in-memory mock database na nire-reseed tuwing bubuksan ang app.");

  // 2 ── Overview
  s = pres.addSlide({ masterName: "Content", sectionTitle: "Intro" });
  s.addText("One system, three users", { placeholder: "title" });
  const users = [
    [fa.FaUtensils, "Customer", "Browses the menu and orders. No login. Gets an ORD-1001 reference."],
    [fa.FaClipboardList, "Manager", "Adds, edits, deletes and marks dishes sold out."],
    [fa.FaCashRegister, "Cashier", "Applies discounts and VAT, takes cash, prints the receipt."],
  ];
  for (let i = 0; i < 3; i++) {
    const x = 0.5 + i * 3.05;
    card(s, x, 1.25, 2.85, 2.05, users[i][1] + " card");
    s.addShape(pres.shapes.OVAL, { x: x + 0.3, y: 1.5, w: 0.6, h: 0.6, fill: { color: C.text2 }, line: { color: C.text2 }, objectName: users[i][1] + " icon circle" });
    s.addImage({ data: await icon(users[i][0], "E9A83B"), x: x + 0.45, y: 1.65, w: 0.3, h: 0.3, altText: users[i][1] + " icon", objectName: users[i][1] + " icon" });
    s.addText(users[i][1], { x: x + 0.3, y: 2.2, w: 2.35, h: 0.4, fontSize: 18, bold: true, color: C.text1, margin: 0, isTextBox: true, objectName: users[i][1] + " name" });
    s.addText(users[i][2], { x: x + 0.3, y: 2.6, w: 2.35, h: 0.65, fontSize: 13, color: C.accent4, margin: 0, valign: "top", isTextBox: true, objectName: users[i][1] + " text" });
  }
  const layers = ["Swing UI (frontend)", "Services (rules)", "MockDatabase (data)"];
  for (let i = 0; i < 3; i++) {
    const x = 0.5 + i * 3.05;
    s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x, y: 3.75, w: 2.85, h: 0.75, rectRadius: 0.08,
      fill: { color: i === 1 ? C.accent1 : C.text2 }, line: { color: i === 1 ? C.accent1 : C.text2 }, objectName: "Layer " + (i + 1) });
    s.addText(layers[i], { x, y: 3.75, w: 2.85, h: 0.75, fontSize: 15, bold: true, align: "center", valign: "middle",
      color: i === 1 ? C.text1 : C.background1, margin: 0, isTextBox: true, objectName: "Layer " + (i + 1) + " label" });
    if (i < 2) s.addShape(pres.shapes.RIGHT_ARROW, { x: x + 2.88, y: 4.0, w: 0.14, h: 0.25, fill: { color: C.accent4 }, line: { color: C.accent4 }, objectName: "Arrow " + (i + 1) });
  }
  s.addText("The backend has no Swing code. The UI only calls the services.", { x: 0.5, y: 4.6, w: 9, h: 0.35, fontSize: 13, italic: true, color: C.accent4, margin: 0, isTextBox: true, objectName: "Layer note" });
  s.addNotes("Tatlo ang user. Customer: nag-o-order nang walang login. Manager: nag-aayos ng menu. Cashier: nagbi-bill at nagbibigay ng resibo. Sa ilalim, tatlong layer: ang UI ay tumatawag lang sa services, at ang services lang ang humahawak sa MockDatabase. Walang Swing import sa backend.");

  // 3 ── Customer flow
  pres.addSection({ title: "Flow" });
  s = pres.addSlide({ masterName: "Content", sectionTitle: "Flow" });
  s.addText("Customer: order without logging in", { placeholder: "title" });
  shot(s, "2-customer-cart.png", 0.5, 1.25, 5.3, "Customer screen with two dishes in the cart", "Customer screenshot");
  const steps = [["Browse", "Pick a category chip or search"], ["Add to cart", "Change quantities with − and +"],
    ["Place order", "Dine-in or take-out, name optional"], ["Get a reference", "ORD-1004 with a timestamp, status Pending"]];
  steps.forEach((st, i) => {
    const y = 1.3 + i * 0.85;
    num(s, i + 1, 6.15, y, "Step " + (i + 1));
    s.addText([{ text: st[0], options: { bold: true, color: C.text1, fontSize: 15, breakLine: true } },
      { text: st[1], options: { color: C.accent4, fontSize: 13 } }],
      { x: 6.7, y: y - 0.05, w: 2.8, h: 0.72, margin: 0, valign: "top", isTextBox: true, objectName: "Step " + (i + 1) + " text" });
  });
  s.addNotes("Sa customer screen, pipili ng ulam, i-a-add sa cart, at ia-adjust ang quantity. Pag Place order, tine-check ng OrderService kung may laman ang cart at kung may naging sold out. Kapag ok, may bagong Order na may ORD number galing sa static counter, at Pending ang status.");

  // 4 ── Hidden staff login
  s = pres.addSlide({ masterName: "Content", sectionTitle: "Flow" });
  s.addText("Hidden staff login", { placeholder: "title" });
  shot(s, "3-login.png", 0.5, 1.2, 2.95, "Staff sign-in dialog", "Login screenshot");
  card(s, 3.85, 1.25, 5.65, 1.25, "Open login card");
  s.addText([{ text: "Two ways to open it", options: { bold: true, fontSize: 15, color: C.text1, breakLine: true } },
    { text: "Press Ctrl + Shift + L", options: { bullet: true, fontSize: 14, color: C.text1, breakLine: true } },
    { text: "Double-click the TasteHaven logo or the footer", options: { bullet: true, fontSize: 14, color: C.text1 } }],
    { x: 4.1, y: 1.35, w: 5.2, h: 1.05, margin: 0, valign: "top", paraSpaceAfter: 3, isTextBox: true, objectName: "Open login text" });
  s.addTable([
    [{ text: "Role", options: { bold: true, color: C.background1, fill: { color: C.text2 } } },
     { text: "Username", options: { bold: true, color: C.background1, fill: { color: C.text2 } } },
     { text: "Password", options: { bold: true, color: C.background1, fill: { color: C.text2 } } }],
    ["Manager", "manager", "manager123"], ["Cashier", "cashier", "cashier123"],
  ], { x: 3.85, y: 2.75, w: 5.65, colW: [1.65, 2.0, 2.0], fontSize: 13, color: C.text1, rowH: 0.36,
    border: { type: "solid", pt: 0.75, color: HEX.line }, objectName: "Credentials table" });
  s.addText([{ text: "if (user instanceof Manager)  →  Manager screen", options: { breakLine: true } },
    { text: "else  →  Cashier screen" }],
    { x: 3.85, y: 4.05, w: 5.65, h: 0.75, fontFace: "Courier New", fontSize: 13, color: C.background1,
      fill: { color: C.text2 }, margin: [6, 12, 6, 12], valign: "middle", isTextBox: true, objectName: "Routing code" });
  s.addNotes("Walang login button na nakikita ng customer. Ctrl+Shift+L o double-click sa logo. Pag nag-login, ang MainFrame.routeTo ay gumagamit ng instanceof bago mag-downcast: Manager papunta sa menu management, Cashier papunta sa billing.");

  // 5 ── Manager
  s = pres.addSlide({ masterName: "Content", sectionTitle: "Flow" });
  s.addText("Manager: keep the menu up to date", { placeholder: "title" });
  shot(s, "4-manager.png", 0.5, 1.25, 5.3, "Manager menu management screen", "Manager screenshot");
  const mgr = [[fa.FaEdit, "Menu CRUD", "Add, edit, delete, sold out, photo"],
    [fa.FaShieldAlt, "Validation", "Name required and unique, ₱0 < price ≤ ₱10,000"],
    [fa.FaSyncAlt, "Live update", "Sold out shows on the customer screen at once"]];
  for (let i = 0; i < 3; i++) {
    const y = 1.3 + i * 1.12;
    s.addShape(pres.shapes.OVAL, { x: 6.15, y, w: 0.48, h: 0.48, fill: { color: C.text2 }, line: { color: C.text2 }, objectName: mgr[i][1] + " circle" });
    s.addImage({ data: await icon(mgr[i][0], "E9A83B"), x: 6.27, y: y + 0.12, w: 0.24, h: 0.24, altText: mgr[i][1] + " icon", objectName: mgr[i][1] + " icon" });
    s.addText([{ text: mgr[i][1], options: { bold: true, fontSize: 15, color: C.text1, breakLine: true } },
      { text: mgr[i][2], options: { fontSize: 13, color: C.accent4 } }],
      { x: 6.8, y: y - 0.04, w: 2.7, h: 0.95, margin: 0, valign: "top", isTextBox: true, objectName: mgr[i][1] + " text" });
  }
  s.addNotes("Sa manager screen: table ng lahat ng ulam at form para mag-add o mag-edit. May validation sa UI at sa MenuService mismo. Pag nag-mark ng sold out, tatawag ang service ng fireChanged, kaya agad mag-a-update ang customer screen. Observer pattern ito.");

  // 6 ── Cashier
  s = pres.addSlide({ masterName: "Content", sectionTitle: "Flow" });
  s.addText("Cashier: bill, charge and receipt", { placeholder: "title" });
  shot(s, "5-cashier.png", 0.5, 1.25, 5.3, "Cashier billing screen for order ORD-1003", "Cashier screenshot");
  card(s, 6.15, 1.25, 3.35, 3.2, "Bill card");
  s.addText("ORD-1003 · Senior/PWD + VAT", { x: 6.4, y: 1.4, w: 2.9, h: 0.35, fontSize: 13, bold: true, color: C.accent4, margin: 0, isTextBox: true, objectName: "Bill heading" });
  s.addTable([["Subtotal", "₱695.00"], ["Less 20%", "−₱139.00"], ["Service 10%", "₱0.00"], ["VAT 12%", "₱66.72"]],
    { x: 6.4, y: 1.8, w: 2.9, colW: [1.6, 1.3], fontSize: 13, color: C.text1, rowH: 0.3, margin: 0,
      border: { type: "none" }, align: "left", objectName: "Bill lines" });
  s.addText("₱622.72", { x: 6.4, y: 3.05, w: 2.9, h: 0.65, fontSize: 36, bold: true, color: C.text1, margin: 0, isTextBox: true, objectName: "Total" });
  s.addText("Total due. Discount first, then service, then VAT.", { x: 6.4, y: 3.7, w: 2.9, h: 0.6, fontSize: 12, color: C.accent4, margin: 0, valign: "top", isTextBox: true, objectName: "Total note" });
  s.addText("Cash ₱1,000  →  change ₱377.28  →  Paid  →  receipt (.txt)", { x: 0.5, y: 4.6, w: 9, h: 0.35, fontSize: 13, bold: true, color: C.accent2, margin: 0, isTextBox: true, objectName: "Pay line" });
  s.addNotes("Pipili ang cashier ng order. Discount: none, Senior/PWD 20% na may ID, o custom percent. May toggle ang VAT 12% at service charge 10%. Halimbawa ang ORD-1003: 695 bawas 20% ay 556, plus VAT 66.72, total 622.72. Cash 1,000, sukli 377.28. Pag Charge, Paid na ang order at lalabas ang resibo na puwedeng i-save bilang .txt.");

  // 7 ── Four pillars
  pres.addSection({ title: "OOP" });
  s = pres.addSlide({ masterName: "Content", sectionTitle: "OOP" });
  s.addText("The four pillars of OOP", { placeholder: "title" });
  const pillars = [
    [fa.FaLock, "Encapsulation", "Private fields with getters. The password has no getter, only checkPassword()."],
    [fa.FaSitemap, "Inheritance", "Manager and Cashier extend User, which extends Person."],
    [fa.FaRandom, "Polymorphism", "discount.computeDeduction() runs the right version at runtime."],
    [fa.FaLayerGroup, "Abstraction", "Abstract Discount and User; interfaces Billable and Identifiable."],
  ];
  for (let i = 0; i < 4; i++) {
    const x = 0.5 + (i % 2) * 4.6, y = 1.25 + Math.floor(i / 2) * 1.85;
    card(s, x, y, 4.4, 1.65, pillars[i][1] + " card");
    s.addShape(pres.shapes.OVAL, { x: x + 0.3, y: y + 0.3, w: 0.55, h: 0.55, fill: { color: C.accent1 }, line: { color: C.accent1 }, objectName: pillars[i][1] + " circle" });
    s.addImage({ data: await icon(pillars[i][0], "1F1D1A"), x: x + 0.44, y: y + 0.44, w: 0.27, h: 0.27, altText: pillars[i][1] + " icon", objectName: pillars[i][1] + " icon" });
    s.addText(pillars[i][1], { x: x + 1.05, y: y + 0.3, w: 3.15, h: 0.4, fontSize: 18, bold: true, color: C.text1, margin: 0, isTextBox: true, objectName: pillars[i][1] + " name" });
    s.addText(pillars[i][2], { x: x + 1.05, y: y + 0.72, w: 3.15, h: 0.8, fontSize: 13, color: C.accent4, margin: 0, valign: "top", isTextBox: true, objectName: pillars[i][1] + " text" });
  }
  s.addNotes("Apat na pillars. Encapsulation: private ang fields, at walang getter ang password. Inheritance: Manager at Cashier ay User, at ang User ay Person. Polymorphism: ang computeDeduction ay iba-iba depende sa klase ng discount, runtime ang pumipili. Abstraction: abstract classes na Discount at User, at mga interface na Billable at Identifiable.");

  // 8 ── Nine modules
  s = pres.addSlide({ masterName: "Content", sectionTitle: "OOP" });
  s.addText("Where the 9 modules appear", { placeholder: "title" });
  const mods = [
    ["Designing Methods", "public final getFullName()"], ["Static Members", "Order.nextOrderNumber"],
    ["Overloading", "Cart.add(item) / add(item, qty)"], ["Constructors", "Order(...) chained with this(...)"],
    ["Encapsulation", "Immutable Receipt, OrderItem"], ["Inheritance", "Cashier extends User"],
    ["Abstract Classes", "Discount.computeDeduction()"], ["Interfaces", "Billable with default methods"],
    ["Polymorphism", "computeDeduction() override"],
  ];
  for (let i = 0; i < 9; i++) {
    const x = 0.5 + (i % 3) * 3.05, y = 1.2 + Math.floor(i / 3) * 1.27;
    card(s, x, y, 2.85, 1.1, "Module " + (i + 1) + " card");
    s.addText(String(i + 1), { x: x + 0.2, y: y + 0.15, w: 0.5, h: 0.8, fontSize: 32, bold: true, color: C.accent1, margin: 0, valign: "middle", isTextBox: true, objectName: "Module " + (i + 1) + " number" });
    s.addText([{ text: mods[i][0], options: { bold: true, fontSize: 14, color: C.text1, breakLine: true } },
      { text: mods[i][1], options: { fontSize: 11, color: C.accent4 } }],
      { x: x + 0.75, y: y + 0.15, w: 2.0, h: 0.8, margin: 0, valign: "middle", isTextBox: true, objectName: "Module " + (i + 1) + " text" });
  }
  s.addNotes("Ito ang siyam na module ng IT1908 at kung saan sila makikita sa code. May comment na [MODULE n] sa source kaya madaling hanapin kapag tinanong.");

  // 9 ── Demo / close
  pres.addSection({ title: "Close" });
  s = pres.addSlide({ masterName: "Dark", sectionTitle: "Close" });
  s.addImage({ path: LOGO, x: 0.7, y: 0.6, w: 0.7, h: 0.7, altText: "TasteHaven logo", objectName: "Logo" });
  s.addText("Live demo", { x: 0.7, y: 1.5, w: 8.6, h: 0.7, fontSize: 36, bold: true, color: C.background1, margin: 0, isTextBox: true, objectName: "Demo title" });
  const demo = ["Customer places an order", "Manager marks a dish sold out", "Cashier charges with Senior 20% + VAT", "Save the receipt as .txt"];
  demo.forEach((d, i) => {
    const y = 2.4 + i * 0.55;
    num(s, i + 1, 0.7, y, "Demo " + (i + 1));
    s.addText(d, { x: 1.25, y, w: 7, h: 0.38, fontSize: 16, color: C.background1, margin: 0, valign: "middle", isTextBox: true, objectName: "Demo " + (i + 1) + " text" });
  });
  s.addText("Thank you", { x: 6.3, y: 4.6, w: 3, h: 0.5, fontSize: 20, bold: true, color: C.accent1, align: "right", margin: 0, isTextBox: true, objectName: "Thanks" });
  s.addNotes("Live demo na: mag-order bilang customer, Ctrl+Shift+L para sa manager at i-sold out ang isang ulam, tapos cashier: Senior 20% at VAT, cash, Charge, at Save as .txt. Salamat po.");

  await pres.writeFile({ fileName: OUT });
  await applyTheme(OUT, THEME);
  console.log("wrote " + OUT);
})();
