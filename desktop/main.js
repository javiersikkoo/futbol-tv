const { app, BrowserWindow, Menu, shell } = require("electron");
const BASE = "https://futbol.jmariscalserrano.workers.dev";

function crear() {
  const w = new BrowserWindow({
    width: 1280, height: 760, minWidth: 800, minHeight: 500,
    backgroundColor: "#070b14", autoHideMenuBar: true, title: "La Grada",
    webPreferences: { contextIsolation: true, nodeIntegration: false, autoplayPolicy: "no-user-gesture-required" }
  });
  w.loadURL(BASE);
  w.webContents.setWindowOpenHandler(({ url }) => {
    if (!url.startsWith(BASE)) shell.openExternal(url);
    return { action: "deny" };
  });
  w.webContents.on("before-input-event", (e, k) => {
    if (k.type !== "keyDown") return;
    if (k.key === "F11") { w.setFullScreen(!w.isFullScreen()); e.preventDefault(); }
    if (k.key === "Escape" && w.isFullScreen()) { w.setFullScreen(false); e.preventDefault(); }
    if (k.key === "F5") { w.reload(); e.preventDefault(); }
    if (k.key === "F12") { w.webContents.toggleDevTools(); e.preventDefault(); }
  });
  return w;
}

app.whenReady().then(() => {
  Menu.setApplicationMenu(Menu.buildFromTemplate([
    ...(process.platform === "darwin" ? [{ role: "appMenu" }] : []),
    { label: "Ver", submenu: [{ role: "reload" }, { role: "togglefullscreen" }, { type: "separator" }, { role: "zoomIn" }, { role: "zoomOut" }, { role: "resetZoom" }] },
    { label: "Editar", submenu: [{ role: "copy" }, { role: "paste" }, { role: "selectAll" }] }
  ]));
  crear();
  app.on("activate", () => { if (BrowserWindow.getAllWindows().length === 0) crear(); });
});
app.on("window-all-closed", () => { if (process.platform !== "darwin") app.quit(); });
