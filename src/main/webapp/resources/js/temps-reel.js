// Keeps the page up to date: when the server says something moved in the waiting room,
// press the page's hidden or visible "actualiser" button (or load the page again).
function ecouterSalleAttente(contexte, boutonId) {
    const protocole = location.protocol === 'https:' ? 'wss://' : 'ws://';
    const socket = new WebSocket(protocole + location.host + contexte + '/ws/attente');
    socket.onmessage = function () {
        const bouton = document.getElementById(boutonId);
        if (bouton) {
            bouton.click();
        } else {
            location.href = location.href;
        }
    };
    // The server restarted or the network dropped: try again
    socket.onclose = function () {
        setTimeout(function () {
            ecouterSalleAttente(contexte, boutonId);
        }, 3000);
    };
}
