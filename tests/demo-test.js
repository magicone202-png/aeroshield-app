const fs=require('fs'),vm=require('vm'),assert=require('assert');
const html=fs.readFileSync('app/src/main/assets/index.html','utf8');
const script=html.match(/<script>([\s\S]*?)<\/script>/)[1];
new vm.Script(script);
const ctx={Date,Number,Math,console};
vm.createContext(ctx);
for(const marker of ['var KINDS=','var STEPS=','function esc(','function hm(','var demoAlarm=','function demoStation(','function demoResident(','function alertArt(','function overHtml(']){
 const start=script.indexOf(marker);
 assert(start>=0,marker);
 const end=marker==='function overHtml('?script.indexOf('\nfunction resHtml',start):script.indexOf('\n',start);
 vm.runInContext(script.slice(start,end),ctx);
}
for(let kind=0;kind<3;kind++){
 ctx.demoAlarm={on:true,kind,house:42,test:true,ack:0,at:123};
 assert(ctx.demoResident().includes('ТЕСТ · дом 42'));
 assert(ctx.demoResident().includes('<svg'));
 assert(ctx.demoResident().includes(ctx.KINDS[kind][0]));
 assert(ctx.demoStation().includes('Ожидается ответ'));
 ctx.demoAlarm.ack=1;
 assert(ctx.demoStation().includes('Подтверждено'));
}
ctx.demoAlarm=null;
assert(ctx.demoResident().includes('Тестовых тревог нет'));
console.log('Three demo screen scenarios passed');


function block(start,end) {
  const pos=script.indexOf(start),stop=script.indexOf(end,pos+start.length);
  assert(pos>=0&&stop>pos,start);
  vm.runInContext(script.slice(pos,stop),ctx);
}
block('function validAlarm(', 'function pollStation(');
block('function alarmNow(', 'function overHtml(');
block('function validWeather(', 'function loadWeather(');
assert(ctx.validAlarm({on:true,kind:2,seq:42,ack:0}));
assert(!ctx.validAlarm({on:true,kind:9,seq:42,ack:0}));
assert(!ctx.validStation({co:10,alarm:{on:true,kind:1,seq:5,ack:0}}));
assert(!ctx.validWeather({temperature_2m:1}));
let fullWeather={temperature_2m:1,relative_humidity_2m:80,apparent_temperature:-1,precipitation:0,weather_code:3,wind_speed_10m:1,wind_direction_10m:90,surface_pressure:1000};
assert(ctx.validWeather(fullWeather));
ctx.NATIVE=true;ctx.N={watching:true,linkOk:false,alarmOn:true,kind:1,seq:42,ack:0};
ctx.R={on:false,kind:0,seq:41,ack:0,_ok:Date.now()};
let latest=ctx.alarmNow();
assert(latest.on&&latest.lost&&latest.seq===42);
assert(ctx.overHtml(latest).includes('отбой не подтверждён'));
assert(ctx.overHtml(latest).includes('disabled'));
assert(ctx.overHtml({on:true,kind:99,ack:0})==='');
assert(ctx.overHtml({kind:1,ack:2}).includes('Подтвердите получение'));
assert(!ctx.overHtml({kind:1,ack:2}).includes('Пройдите в укрытие'));
assert(ctx.overHtml({kind:2,ack:0,pending:true}).includes('Отправка ответа'));
console.log('Invalid payload, stale alarm, acknowledgement labels and weather validation passed');

// Unlocking audio on interaction must not trigger a siren.
let sounds=0;
ctx.window={AudioContext:function(){this.resume=()=>{};this.currentTime=0;this.createOscillator=()=>{sounds++;return {frequency:{},connect(){},start(){},stop(){}}};this.createGain=()=>({gain:{},connect(){}});this.destination={}}};
ctx.actx=null;
let start=script.indexOf('function beep(');vm.runInContext(script.slice(start,script.indexOf('\n',start)),ctx);
ctx.beep(0);assert.strictEqual(sounds,0);ctx.beep(3,988);assert.strictEqual(sounds,3);
console.log('Audio unlock is silent');


// A reconnect must refresh only the dispatcher session and pull current state.
(async()=>{
 const calls=[]; const rc={Date, Number, Math, console, Promise, S:null, KS:'old', KR:'resident-token', stationPolling:false, stationPollPromise:null, stationRefreshBusy:false, configGeneration:0, CFG:{pinS:'1234'}, draw(){}, toast(){}, ls(){}, detect(){}, validStation:ctx.validStation,
 login:async()=>{calls.push('login');return 'new'},
 req:async(method,url,data)=>{calls.push(url);assert.equal(data.k,'new');return {code:200,json:{alarm:{on:false},co:1,danger:50,lvl:0,ev:[]}}}};
 vm.createContext(rc);
 vm.runInContext(script.slice(script.indexOf('function pollStation('),script.indexOf('function pollRes(')),rc);
 await rc.refreshStation();
 assert.deepEqual(calls,['login','/api/state']);assert.equal(rc.KR,'resident-token');assert.equal(rc.KS,'new');assert.equal(rc.S._lost,false);assert.equal(rc.stationRefreshBusy,false);
 console.log('Dispatcher reconnect preserves resident session and fetches fresh state');
})().catch(err=>{console.error(err);process.exitCode=1;});
