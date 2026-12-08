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
