// "Tester mon matériel": asks the browser for the camera and the microphone
function testerMateriel() {
    const resultat = document.getElementById("materiel-resultat");
    const video = document.getElementById("materiel-video");
    const connexion = navigator.onLine ? "Connexion : OK. " : "Connexion : absente. ";

    if (!navigator.mediaDevices) {
        resultat.textContent = connexion + "Ce navigateur ne permet pas de tester la caméra et le micro.";
        return;
    }
    navigator.mediaDevices.getUserMedia({video: true, audio: true})
        .then(function (flux) {
            video.srcObject = flux;
            video.hidden = false;
            resultat.textContent = connexion + "Caméra : OK. Micro : OK.";
        })
        .catch(function () {
            resultat.textContent = connexion + "Caméra ou micro inaccessible : vérifiez les autorisations.";
        });
}
