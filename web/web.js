/* Nur für die Web-Version (iPhone, iPad, PC). Läuft nach dem Skript der App und ergänzt, was dort die Android-Hülle übernimmt. */
(()=>{
  const IOS=/iPhone|iPad|iPod/.test(navigator.userAgent)||(/Macintosh/.test(navigator.userAgent)&&navigator.maxTouchPoints>1);
  const ANDROID=/Android/.test(navigator.userAgent);
  const HOME=navigator.standalone===true||matchMedia("(display-mode: standalone)").matches;
  const TX={
    de:{pdfIos:"PDF drucken oder sichern", web:"Web-Version",
      io:"„Teilen“ schickt deine Rezepte per WhatsApp, Signal oder Mail. Auf dem anderen Gerät die ganze Nachricht kopieren, hier einfügen und auf Importieren tippen.",
      iosPrint:"Auf den Knopf tippen und dann „Drucken“ wählen. Danach einen Deckel nachmessen: Weicht die Größe ab, oben „Druckgröße anpassen“ ändern.",
      home:"Als App nutzen: in Safari auf „Teilen“ tippen, dann „Zum Home-Bildschirm“. So bleiben auch deine Rezepte sicher gespeichert.",
      android:"Für Android gibt es die richtige App.", get:"App laden"},
    en:{pdfIos:"Print or save PDF", web:"Web version",
      io:"“Share” sends your recipes via WhatsApp, Signal or email. On the other device, copy the whole message, paste it here and tap Import.",
      iosPrint:"Tap the button, then choose “Print”. Measure one lid afterwards: if the size is off, change “Adjust print size” above.",
      home:"Use it like an app: in Safari, tap “Share”, then “Add to Home Screen”. This also keeps your recipes safely stored.",
      android:"There's a full app for Android.", get:"Get the app"}
  }[LANG];
  T[LANG].infoWeb=TX.web; T[LANG].ioHelp=TX.io;
  $('[data-i18n="ioHelp"]').textContent=TX.io;

  /* PDF: auf iPhone und iPad über das Teilen-Menü (Drucken, In Dateien sichern), sonst als Download */
  const pdf=$("#pdf");
  pdf.hidden=false;
  if(IOS){
    pdf.textContent=TX.pdfIos; $("#pv").hidden=true; $("#png").hidden=true;
    const p=document.createElement("p"); p.className="help"; p.textContent=TX.iosPrint;
    $(".actions").after(p);
  }
  function download(blob,name){
    const u=URL.createObjectURL(blob), a=document.createElement("a");
    a.href=u; a.download=name; document.body.append(a); a.click(); a.remove();
    setTimeout(()=>URL.revokeObjectURL(u),60000);
  }
  pdf.onclick=async()=>{
    const cells=sheetCells(); if(!cells.length) return;
    const name=t("pdfName"), blob=makePdf(paginate(cells));
    if(IOS&&navigator.canShare){
      const f=new File([blob],name,{type:"application/pdf"});
      if(navigator.canShare({files:[f]})){
        try{await navigator.share({files:[f]}); return}
        catch(e){if(e&&e.name==="AbortError") return}
      }
    }
    download(blob,name);
  };
  if(S.tab==="print") renderPrint();

  /* Import: auch die ganze kopierte Nachricht annehmen, nicht nur den Code darin */
  $("#ioimp").addEventListener("click",()=>{
    const ta=$("#iotext"), s=ta.value, i=s.indexOf("{"), j=s.lastIndexOf("}");
    if(i>0&&j>i&&s.trim()[0]!=="[") ta.value=s.slice(i,j+1);
  },true);

  /* Einmaliger Hinweis oben */
  if(!HOME&&(IOS||ANDROID)&&!lsGet("poddeckel-webtip")){
    const d=document.createElement("div"), r=document.createElement("div"), s=document.createElement("span"), x=document.createElement("button");
    d.className="upd nopv"; r.className="updrow"; s.textContent=IOS?TX.home:TX.android; r.append(s);
    if(ANDROID){const g=document.createElement("button"); g.type="button"; g.className="primary"; g.textContent=TX.get; g.onclick=()=>openLink(REPO_URL()+"/releases/latest"); r.append(g)}
    x.type="button"; x.className="quiet"; x.textContent="✕"; x.setAttribute("aria-label",t("close"));
    x.onclick=()=>{d.remove(); lsSet("poddeckel-webtip","1")};
    r.append(x); d.append(r); $("#upd").after(d);
  }
  if("serviceWorker" in navigator) navigator.serviceWorker.register("sw.js").catch(()=>{});
})();
