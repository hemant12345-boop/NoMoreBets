const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

exports.sendAlert = functions.https.onRequest(async (req, res) => {
  // Allow cross-origin requests from the app
  res.set("Access-Control-Allow-Origin", "*");
  if (req.method === "OPTIONS") {
    res.set("Access-Control-Allow-Methods", "POST");
    res.set("Access-Control-Allow-Headers", "Content-Type");
    res.status(204).send("");
    return;
  }

  const { token, title, body } = req.body;

  if (!token || !title || !body) {
    res.status(400).json({ error: "Missing token, title, or body" });
    return;
  }

  try {
    await admin.messaging().send({
      token: token,
      notification: { title: title, body: body },
      android: {
        priority: "high",
        notification: { sound: "default", channelId: "partner_alerts" }
      }
    });
    res.status(200).json({ success: true });
  } catch (error) {
    console.error("Error sending message:", error);
    res.status(500).json({ error: error.message });
  }
});