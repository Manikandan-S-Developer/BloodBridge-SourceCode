import { initializeApp } from "https://www.gstatic.com/firebasejs/10.7.1/firebase-app.js";
import { getFirestore, collection, onSnapshot, query, orderBy, limit } from "https://www.gstatic.com/firebasejs/10.7.1/firebase-firestore.js";

// TODO: Replace with your actual web app configuration
const firebaseConfig = {
    apiKey: "AIzaSyDerWmbBZHIOmmSVNpUW-AncuL_F6nRNGM", // From your google-services.json
    authDomain: "blood-bridge-d59d5.firebaseapp.com",
    projectId: "blood-bridge-d59d5",
    storageBucket: "blood-bridge-d59d5.firebasestorage.app",
    messagingSenderId: "421954186097",
    appId: "1:421954186097:web:generic_placeholder" // You usually need a web app ID
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const db = getFirestore(app);

// DOM Elements
const requestsTable = document.getElementById('requestsTable');
const donorsTable = document.getElementById('donorsTable');
const requestCount = document.getElementById('requestCount');
const donorCount = document.getElementById('donorCount');

// Initialize
console.log("Initializing Dashboard...");

// 1. Listen for Blood Requests
const requestsQuery = query(
    collection(db, "requests"),
    limit(50)
);

onSnapshot(requestsQuery, (snapshot) => {
    requestCount.textContent = snapshot.size;
    requestsTable.innerHTML = '';
    
    if (snapshot.empty) {
        requestsTable.innerHTML = '<tr><td colspan="6" class="loading">No requests found.</td></tr>';
        return;
    }

    snapshot.forEach((doc) => {
        const data = doc.data();
        const row = document.createElement('tr');
        row.innerHTML = `
            <td><div style="font-weight: 500">${data.patientName || 'Unknown'}</div><div style="font-size:0.8em; color:#666">${data.contact || ''}</div></td>
            <td><span class="blood-group">${data.bloodGroup || '?'}</span></td>
            <td>${data.units || '1'}</td>
            <td>${data.hospital || data.location || 'N/A'}</td>
            <td>${data.reason || '-'}</td>
            <td style="font-size:0.85em; color:#666">${new Date().toLocaleDateString()}</td>
        `;
        requestsTable.appendChild(row);
    });
}, (error) => {
    console.error("Error fetching requests:", error);
    requestsTable.innerHTML = `<tr><td colspan="6" style="color:red; text-align:center">Error: ${error.message}<br>Check console for details.</td></tr>`;
});

// 2. Listen for Donors
const donorsQuery = query(
    collection(db, "donors"),
    limit(50)
);

onSnapshot(donorsQuery, (snapshot) => {
    donorCount.textContent = snapshot.size;
    donorsTable.innerHTML = '';

    if (snapshot.empty) {
        donorsTable.innerHTML = '<tr><td colspan="5" class="loading">No donors registered yet.</td></tr>';
        return;
    }

    snapshot.forEach((doc) => {
        const data = doc.data();
        const row = document.createElement('tr');
        row.innerHTML = `
            <td><div style="font-weight: 500">${data.name || 'Anonymous'}</div><div style="font-size:0.8em; color:#666">${data.email || ''}</div></td>
            <td><span class="blood-group">${data.bloodGroup || '?'}</span></td>
            <td>${data.age || 'N/A'}</td>
            <td>${data.location || data.address || '-'}</td>
            <td>${data.lastDonationDate || 'Never'}</td>
        `;
        donorsTable.appendChild(row);
    });
}, (error) => {
    console.error("Error fetching donors:", error);
    donorsTable.innerHTML = `<tr><td colspan="5" style="color:red; text-align:center">Error: ${error.message}</td></tr>`;
});
