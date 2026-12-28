const $ = id => document.getElementById(id);
const video = $('video'), overlay = $('overlay');
const MODELS = 'https://cdn.jsdelivr.net/npm/@vladmandic/face-api@1.7.15/model/';
let known = [], latest = [];


$('notify').onclick = async () => {
    const result = await Notification.requestPermission();
    $('status').textContent = 'Notifications: ' + result;
};

async function start() {
    await faceapi.nets.tinyFaceDetector.loadFromUri(MODELS);
    await faceapi.nets.faceLandmark68Net.loadFromUri(MODELS);
    await faceapi.nets.faceRecognitionNet.loadFromUri(MODELS);
    await loadFaces();
    await loadEvents();
    $('status').textContent = 'Ready';
    detect();
}

$('camera').onclick = async () => {
    video.srcObject = await navigator.mediaDevices.getUserMedia({ video: true });
    video.play();
};

$('file').onchange = e => {
    video.srcObject?.getTracks().forEach(t => t.stop());
    video.srcObject = null;
    video.src = URL.createObjectURL(e.target.files[0]);
    video.play();
};


const small = document.createElement('canvas');
small.width = 64; small.height = 48;
const ctx = small.getContext('2d', { willReadFrequently: true });
let previous, lastMotion = 0, streak = 0, lastEvent = 0;

function hasMotion() {
    ctx.drawImage(video, 0, 0, 64, 48);
    const now = ctx.getImageData(0, 0, 64, 48).data;
    let changed = 0;
    if (previous) {
        for (let i = 0; i < now.length; i += 4) {
            if (Math.abs(now[i] - previous[i]) > 30) changed++;
        }
    }
    previous = now;
    return changed > 60; // about 2% of the pixels
}

async function detect() {
    if (video.readyState >= 2) {
        if (hasMotion()) lastMotion = Date.now();

        if (Date.now() - lastMotion < 3000) {
            latest = await faceapi
                .detectAllFaces(video, new faceapi.TinyFaceDetectorOptions())
                .withFaceLandmarks()
                .withFaceDescriptors();

            const size = { width: video.videoWidth, height: video.videoHeight };
            faceapi.matchDimensions(overlay, size);
            faceapi.resizeResults(latest, size).forEach(f => {
                new faceapi.draw.DrawBox(f.detection.box, { label: match(f.descriptor) })
                    .draw(overlay);
            });
            await logIfUnknown().catch(console.error);
        }
    }
    setTimeout(detect, 300);
}

async function logIfUnknown() {
    const stranger = latest.some(f => match(f.descriptor) === 'Unknown');
    streak = stranger ? streak + 1 : 0;
    if (streak < 3 || Date.now() - lastEvent < 30000) return;
    lastEvent = Date.now();

    const shot = document.createElement('canvas');
    shot.width = 320;
    shot.height = 320 * video.videoHeight / video.videoWidth;
    shot.getContext('2d').drawImage(video, 0, 0, shot.width, shot.height);
    await api('/api/events', 'POST', { snapshot: shot.toDataURL('image/jpeg', 0.7) });
    if (window.Notification?.permission === 'granted') {
        new Notification('AIalert', { body: 'Unknown person detected' });
    }
    await loadEvents();
}

async function loadEvents() {
    const events = await (await api('/api/events')).json();
    $('events').replaceChildren(...events.map(e => {
        const li = document.createElement('li');
        const img = document.createElement('img');
        img.src = e.snapshot;
        img.width = 160;
        const del = document.createElement('button');
        del.textContent = 'Delete';
        del.onclick = async () => {
            await api('/api/events/' + e.id, 'DELETE');
            loadEvents();
        };
        li.append(img, ` ${e.label}, ${new Date(e.createdAt).toLocaleString()} `, del);
        return li;
    }));
}

function match(descriptor) {
    let best = 'Unknown', bestDistance = 0.5;
    for (const k of known) {
        const d = faceapi.euclideanDistance(descriptor, k.values);
        if (d < bestDistance) { best = k.name; bestDistance = d; }
    }
    return best;
}


async function api(url, method = 'GET', body) {
    const token = document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1];
    const res = await fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json', 'X-XSRF-TOKEN': token },
        body: body && JSON.stringify(body)
    });
    if (!res.ok) throw new Error('Request failed: ' + res.status);
    return res;
}

async function loadFaces() {
    const faces = await (await api('/api/faces')).json();
    known = faces.map(f => ({ ...f, values: JSON.parse(f.embedding) }));
    $('list').replaceChildren(...known.map(f => {
        const li = document.createElement('li');
        const del = document.createElement('button');
        del.textContent = 'Delete';
        del.onclick = async () => {
            await api('/api/faces/' + f.id, 'DELETE');
            loadFaces();
        };
        li.append(f.name + ' ', del);
        return li;
    }));
}

$('enrol').onclick = async () => {
    const name = $('name').value.trim();
    if (!name || latest.length !== 1) {
        $('status').textContent = 'Enter a name and show exactly one face';
        return;
    }
    await api('/api/faces', 'POST', { name, embedding: Array.from(latest[0].descriptor) });
    await loadFaces();
    $('status').textContent = 'Saved ' + name;
};

start();