const { app, BrowserWindow, shell } = require('electron');
const path = require('node:path');

// Desktop shell for the deployed, authenticated cloud workspace.
// Set HITLER_AI_CLOUD_URL at build/runtime to your Cloud Run or Firebase Hosting URL.
const DEFAULT_APP_URL = 'https://gen-lang-client-0422625744-ef71f.web.app';

function createWindow() {
  const win = new BrowserWindow({
    width: 1440,
    height: 920,
    minWidth: 900,
    minHeight: 640,
    backgroundColor: '#08090f',
    autoHideMenuBar: true,
    webPreferences: {
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true
    }
  });

  const target = process.env.HITLER_AI_CLOUD_URL || DEFAULT_APP_URL;
  win.loadURL(target);
  win.webContents.setWindowOpenHandler(({ url }) => {
    if (url.startsWith('https://') || url.startsWith('http://')) shell.openExternal(url);
    return { action: 'deny' };
  });
}

app.whenReady().then(() => {
  createWindow();
  app.on('activate', () => { if (BrowserWindow.getAllWindows().length === 0) createWindow(); });
});
app.on('window-all-closed', () => { if (process.platform !== 'darwin') app.quit(); });
