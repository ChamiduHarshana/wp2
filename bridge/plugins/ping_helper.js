'use strict';

/**
 * Sample WA Toolkit companion plugin demonstrating safe message event handling.
 * Matches exact '.watoolkit' or '.ping' text commands inside owner/self or incoming chats.
 */
module.exports = {
  name: 'watoolkit-ping',
  on: 'text',
  ownerOnly: true,
  async handler({ sock, msg, from, text }) {
    const cmd = String(text || '').trim().toLowerCase();
    if (cmd === '.ping' || cmd === '.watoolkit') {
      await sock.sendMessage(from, {
        text: 'WA Toolkit Bridge is online and healthy.'
      }, { quoted: msg });
    }
  }
};
