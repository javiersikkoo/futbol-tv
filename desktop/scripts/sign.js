const { execFileSync } = require("child_process");

exports.default = async function (context) {
  if (process.platform !== "darwin") return;
  const app = `${context.appOutDir}/${context.packager.appInfo.productFilename}.app`;
  try {
    execFileSync("codesign", ["--force", "--deep", "--sign", "-", app], { stdio: "inherit" });
    console.log("firma ad-hoc ok:", app);
  } catch (e) {
    console.log("firma ad-hoc fallo:", e.message);
  }
};
