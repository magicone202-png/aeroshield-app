const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict'),path=require('node:path');
const root=path.join(__dirname,'../app/src/main/assets'),html=fs.readFileSync(path.join(root,'stations.html'),'utf8');
assert(!/https?:\/\//.test(html),'offline website must not request network');
const js=html.match(/<script>([\s\S]*?)<\/script>/)[1];
const els=new Map();
const make=()=>({style:{},dataset:{},children:[],value:'',innerHTML:'',disabled:false,clientWidth:360,classList:{values:new Set(),add(x){this.values.add(x)},remove(x){this.values.delete(x)},toggle(x,b){b?this.add(x):this.remove(x)}},setAttribute(){},getAttribute(){return this.onclick},append(x){this.children.push(x)},querySelector(){return this.nested??=make()},getContext(){return {canvas:this,scale(){},beginPath(){},moveTo(){},lineTo(){},stroke(){},fillText(){},fillRect(){},arc(){},fill(){}}}});
const tabs=['main','stations','stats','contest','about'].map(t=>Object.assign(make(),{onclick:"showTab('"+t+"')"}));
const document={getElementById(id){if(!els.has(id))els.set(id,make());return els.get(id)},querySelectorAll(){return tabs},createElement:make,addEventListener(){}};
const window={addEventListener(){},scrollTo(){},devicePixelRatio:1};
const ctx=vm.createContext({document,window,requestAnimationFrame:f=>f(),setTimeout:f=>f(),setInterval:()=>0,console});
vm.runInContext(js,ctx);window.onload();
const ev=s=>vm.runInContext(s,ctx);
assert(html.includes('Лестница Наук'));
assert(!html.includes('Наука, творчество, духовность'));
const forumPhotos=[...html.matchAll(/<img src="data:image\/webp;base64,([A-Za-z0-9+/=]+)"/g)];
assert.equal(forumPhotos.length,2,'both forum photos must be embedded');
for(const [i,photo] of ['project-photos/forum-governor.webp','project-photos/forum-team.webp'].entries()){
  const bytes=Buffer.from(forumPhotos[i][1],'base64');
  assert.equal(bytes.toString('ascii',0,4),'RIFF');
  assert.equal(bytes.toString('ascii',8,12),'WEBP');
  assert.deepEqual(bytes,fs.readFileSync(path.join(root,photo)),'embedded photo must match original');
}
assert(html.includes('setTimeout(hideDemoNotice, 30000)'));
assert.equal(ev('Object.keys(stationsData).length'),24);
assert.equal(ev('Object.values(stationsData).filter(s=>s.photo).length'),21);
for(const photo of ev('Object.values(stationsData).map(s=>s.photo).filter(Boolean)')) assert(fs.existsSync(path.join(root,photo)));
assert.equal((document.getElementById('stationsGrid').innerHTML.match(/class="station-card"/g)||[]).length,24);
const counts=['normalCount','warningCount','exceedCount'].reduce((n,k)=>n+Number(document.getElementById(k).innerHTML),0);assert.equal(counts,24);
for(const tab of ['main','stations','stats','contest','about']){ev("showTab('"+tab+"')");assert(document.getElementById(tab+'View').classList.values.has('active'));}
ev("showTab('stats')");assert.equal(document.getElementById('emissionsChart').dataset.rendered,'true');
document.getElementById('stationQuery').value='Шатурская';ev('renderAllStations()');assert.equal((document.getElementById('stationsGrid').innerHTML.match(/class="station-card"/g)||[]).length,1);
ev("openStationModal('shatura')");assert(document.getElementById('stationModal').classList.values.has('active'));assert(document.getElementById('modalStationInfo').innerHTML.includes('station-photos/shatura.webp'));assert(document.getElementById('stationMap').querySelector('.map-grid').children.length===24);
ev('closeStationModal()');assert(!document.getElementById('stationModal').classList.values.has('active'));
ev('refreshAllData()');assert(!document.getElementById('refreshBtn').disabled);
console.log('PASS: offline assets, 24 stations, all five site tabs, search, charts, modal, schematic, refresh');

