/* Utilitaires communs : appels API (JWT), session, affichage et selection de position sur la carte. */
const App = {
  CENTRE: [0.3901, 9.4544], // Libreville
  TOKEN: 'suivicolis_token',
  USER: 'suivicolis_user',

  token() { return localStorage.getItem(App.TOKEN); },
  user() { try { return JSON.parse(localStorage.getItem(App.USER)); } catch (e) { return null; } },
  sauver(rep) {
    localStorage.setItem(App.TOKEN, rep.token);
    localStorage.setItem(App.USER, JSON.stringify({ username: rep.username, nomComplet: rep.nomComplet, role: rep.role }));
  },
  deconnecter() { localStorage.removeItem(App.TOKEN); localStorage.removeItem(App.USER); location.href = 'index.html'; },
  exiger(roles) {
    const u = App.user();
    if (!App.token() || !u || !roles.includes(u.role)) { location.href = 'index.html'; return null; }
    const nom = document.getElementById('nomUtilisateur');
    if (nom) nom.textContent = u.nomComplet + ' (' + u.role + ')';
    return u;
  },
  async api(chemin, opts) {
    opts = opts || {};
    const entetes = { 'Content-Type': 'application/json' };
    if (App.token()) entetes['Authorization'] = 'Bearer ' + App.token();
    const rep = await fetch(chemin, {
      method: opts.method || 'GET', headers: entetes,
      body: opts.body !== undefined ? JSON.stringify(opts.body) : undefined
    });
    if (rep.status === 204) return null;
    let data = null;
    try { data = await rep.json(); } catch (e) { /* pas de corps JSON */ }
    if (rep.status === 401 && App.token() && !opts.sansRedirection) { App.deconnecter(); }
    if (!rep.ok) {
      const err = new Error(data && data.message ? data.message : 'Erreur ' + rep.status);
      err.details = data && data.details ? data.details : null;
      err.status = rep.status;
      throw err;
    }
    return data;
  },
  esc(s) {
    return String(s === null || s === undefined ? '' : s).replace(/[&<>"']/g,
      c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  },
  date(s) { return s ? new Date(s).toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' }) : '—'; },
  fcfa(n) { return n === null || n === undefined ? '—' : Number(n).toLocaleString('fr-FR') + ' FCFA'; },
  MODES: {
    SCOOTER: { emoji: '🛵', nom: 'Scooter' }, ROUTE: { emoji: '🚚', nom: 'Route (camion)' },
    BATEAU: { emoji: '⛴️', nom: 'Bateau' }, AVION: { emoji: '✈️', nom: 'Avion' }
  },
  mode(code) { const m = App.MODES[code]; return m ? m.emoji + ' ' + m.nom : ''; },
  duree(min) {
    if (min === null || min === undefined) return '—';
    if (min < 1) return "moins d'une minute";
    const h = Math.floor(min / 60), m = min % 60;
    return h > 0 ? h + ' h ' + String(m).padStart(2, '0') + ' min' : m + ' min';
  },
  // ---------- GPS : meme demarche que Geolocator (GPS actif ? autorisation ? position haute precision) ----------
  async verifierGps() {
    if (!window.isSecureContext) {
      return { ok: false, message: "Le GPS du navigateur exige une connexion sécurisée : ouvrez le site en HTTPS (lien du tunnel, voir README) ou sur localhost. Sinon, utilisez la simulation." };
    }
    if (!navigator.geolocation) return { ok: false, message: 'Ce navigateur ne gère pas la géolocalisation.' };
    try {
      if (navigator.permissions) {
        const s = await navigator.permissions.query({ name: 'geolocation' });
        if (s.state === 'denied') {
          return { ok: false, message: "Localisation refusée pour ce site : autorisez-la dans les réglages du navigateur (icône à côté de l'adresse), puis rechargez la page." };
        }
        return { ok: true, etat: s.state === 'granted' ? 'Autorisation accordée' : "L'autorisation sera demandée" };
      }
    } catch (e) { /* navigateur sans API de permissions */ }
    return { ok: true, etat: "L'autorisation sera demandée" };
  },
  erreurGps(err) {
    const messages = {
      1: "Autorisation de localisation refusée par l'utilisateur.",
      2: "Position indisponible : activez la localisation (GPS) de l'appareil.",
      3: 'Délai dépassé : la position GPS est trop longue à obtenir, réessayez à découvert.'
    };
    return new Error(messages[err.code] || err.message || 'Erreur de géolocalisation');
  },
  /** Une position unique, avec la precision la plus elevee possible. */
  positionUnique() {
    return new Promise((resolve, reject) => {
      navigator.geolocation.getCurrentPosition(resolve, e => reject(App.erreurGps(e)),
        { enableHighAccuracy: true, timeout: 15000, maximumAge: 0 });
    });
  },
  /** Suivi continu de la position (retourne l'identifiant a passer a clearWatch). */
  suivreGps(surPosition, surErreur) {
    return navigator.geolocation.watchPosition(surPosition, e => surErreur(App.erreurGps(e)),
      { enableHighAccuracy: true, timeout: 20000, maximumAge: 0 });
  },
  distanceKm(a, b) {
    const r = Math.PI / 180, dLat = (b.latitude - a.latitude) * r, dLon = (b.longitude - a.longitude) * r;
    const x = Math.sin(dLat / 2) ** 2 + Math.cos(a.latitude * r) * Math.cos(b.latitude * r) * Math.sin(dLon / 2) ** 2;
    return 6371 * 2 * Math.atan2(Math.sqrt(x), Math.sqrt(1 - x));
  },

  // ---------- Itineraire routier avec le service public OSRM (depart + arrivee -> trace, distance, duree) ----------
  _routes: {},
  async itineraire(depart, arrivee) {
    const cle = [depart.latitude, depart.longitude, arrivee.latitude, arrivee.longitude].map(x => Number(x).toFixed(5)).join(',');
    if (App._routes[cle]) return App._routes[cle];
    const url = 'https://router.project-osrm.org/route/v1/driving/' + depart.longitude + ',' + depart.latitude + ';' +
      arrivee.longitude + ',' + arrivee.latitude + '?overview=full&geometries=geojson';
    const ctrl = new AbortController();
    const delai = setTimeout(() => ctrl.abort(), 9000);
    try {
      const rep = await fetch(url, { signal: ctrl.signal });
      const j = await rep.json();
      if (j.code !== 'Ok' || !j.routes || !j.routes.length) return null;
      const r = j.routes[0];
      const res = { coords: r.geometry.coordinates.map(c => [c[1], c[0]]), distanceKm: r.distance / 1000, dureeMin: r.duration / 60 };
      if (Object.keys(App._routes).length > 40) App._routes = {};
      App._routes[cle] = res;
      return res;
    } catch (e) { return null; } finally { clearTimeout(delai); }
  },
  /** Longueurs cumulees d'un trace [[lat,lng],...] pour deplacer un point le long de la route. */
  cumuler(coords) {
    const cum = [0];
    for (let i = 1; i < coords.length; i++) {
      cum.push(cum[i - 1] + App.distanceKm({ latitude: coords[i - 1][0], longitude: coords[i - 1][1] }, { latitude: coords[i][0], longitude: coords[i][1] }));
    }
    return cum;
  },
  pointSur(coords, cum, fraction) {
    const total = cum[cum.length - 1];
    if (total === 0 || fraction <= 0) return coords[0];
    if (fraction >= 1) return coords[coords.length - 1];
    const cible = total * fraction;
    let i = 1;
    while (i < cum.length - 1 && cum[i] < cible) i++;
    const seg = cum[i] - cum[i - 1] || 1, t = (cible - cum[i - 1]) / seg;
    return [coords[i - 1][0] + (coords[i][0] - coords[i - 1][0]) * t, coords[i - 1][1] + (coords[i][1] - coords[i - 1][1]) * t];
  },
  erreur(el, e) {
    let t = e.message || 'Erreur';
    if (e.details) t += ' — ' + Object.values(e.details).join(' ; ');
    el.className = 'msg err'; el.textContent = t;
  },
  succes(el, t) { el.className = 'msg ok'; el.textContent = t; },
  badge(statut) { return '<span class="badge ' + App.esc(statut) + '">' + App.esc(statut) + '</span>'; },

  /** Carte OpenStreetMap ; un clic place le marqueur et remplit les champs latitude / longitude. */
  carte(id, centre, zoom) {
    const map = L.map(id).setView(centre || App.CENTRE, zoom || 12);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',
      { maxZoom: 19, attribution: '&copy; contributeurs OpenStreetMap' }).addTo(map);
    return map;
  },
  selecteur(id, idLat, idLng) {
    const map = App.carte(id);
    let marqueur = null;
    const poser = (lat, lng, centrer) => {
      if (marqueur) marqueur.setLatLng([lat, lng]); else marqueur = L.marker([lat, lng]).addTo(map);
      document.getElementById(idLat).value = Number(lat).toFixed(6);
      document.getElementById(idLng).value = Number(lng).toFixed(6);
      if (centrer) map.setView([lat, lng], 15);
    };
    map.on('click', e => poser(e.latlng.lat, e.latlng.lng, false));
    return {
      map, poser,
      /** Position GPS de l'appareil (GPS actif, autorisation, haute precision). */
      async positionActuelle(cible) {
        const v = await App.verifierGps();
        if (!v.ok) { App.erreur(cible, new Error(v.message)); return; }
        try {
          const p = await App.positionUnique();
          poser(p.coords.latitude, p.coords.longitude, true);
          App.succes(cible, 'Position trouvée (précision ± ' + Math.round(p.coords.accuracy) + ' m).');
        } catch (e) { App.erreur(cible, e); }
      }
    };
  },
  icone(emoji) {
    return L.divIcon({ html: '<div style="font-size:28px;line-height:28px">' + emoji + '</div>',
      className: '', iconSize: [30, 30], iconAnchor: [15, 15] });
  }
};
