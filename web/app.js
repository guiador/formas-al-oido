'use strict';
const $=id=>document.getElementById(id), VERSION='0.1.0', KEY='formas-session-v1';
const families=['triangle','quad','open','curve','nested'];
function random(seed){return()=>{seed|=0;seed=seed+0x6D2B79F5|0;let t=Math.imul(seed^seed>>>15,1|seed);t=t+Math.imul(t^t>>>7,61|t)^t;return((t^t>>>14)>>>0)/4294967296;};}
function makeFigure(seed,family='mix'){
 const r=random(seed),f=family==='mix'?families[Math.floor(r()*families.length)]:family;
 let shapes=[];if(f==='triangle')shapes=[{points:[[0,-1],[.95,.8],[-.85,.8]],closed:true}];
 if(f==='quad')shapes=[{points:[[-1,-.65],[.8,-.65],[1,.65],[-1,.65]],closed:true}];
 if(f==='open')shapes=[{points:[[-1,.7],[-.5,-.7],[.2,.4],[1,-.4]],closed:false}];
 if(f==='curve')shapes=[{points:Array.from({length:48},(_,i)=>[Math.cos(i*Math.PI/24),.7*Math.sin(i*Math.PI/24)]),closed:true,curve:true}];
 if(f==='nested')shapes=[{points:[[-1,-1],[1,-1],[1,1],[-1,1]],closed:true},{points:[[-.4,-.3],[.4,-.3],[0,.45]],closed:true}];
 const angle=r()*Math.PI*2,s=85+r()*55,cx=270+r()*60,cy=210+r()*30;
 shapes=shapes.map(shape=>({...shape,points:shape.points.map(([x,y])=>[cx+s*(x*Math.cos(angle)-y*Math.sin(angle)),cy+s*(x*Math.sin(angle)+y*Math.cos(angle))])}));
 const vertices=[],edges=[],regions=[];shapes.forEach((shape,si)=>{if(!shape.curve)shape.points.forEach((p,i)=>vertices.push({p,shape:si,index:i}));for(let i=0;i<shape.points.length-(shape.closed?0:1);i++)edges.push({a:shape.points[i],b:shape.points[(i+1)%shape.points.length],shape:si});if(shape.closed)regions.push({p:shape.points.reduce((a,p)=>[a[0]+p[0]/shape.points.length,a[1]+p[1]/shape.points.length],[0,0]),shape:si});});
 return{seed,family:f,shapes,vertices,edges,regions,closed:shapes.every(s=>s.closed)};
}
function distance(p,a,b){const dx=b[0]-a[0],dy=b[1]-a[1],t=Math.max(0,Math.min(1,((p[0]-a[0])*dx+(p[1]-a[1])*dy)/(dx*dx+dy*dy||1)));return Math.hypot(p[0]-a[0]-t*dx,p[1]-a[1]-t*dy);}
function basicStartSteps(){return[
 {step:0,title:'Paso 1 de 4: Izquierda, centro y derecha',instruction:'Escucharás tres señales seguidas: izquierda, centro y derecha, a media altura.'},
 {step:1,title:'Paso 2 de 4: Arriba, centro y abajo',instruction:'Escucharás tres señales verticales: arriba con tono agudo, centro y abajo con tono grave.'},
 {step:2,title:'Paso 3 de 4: Encuentra el punto central',instruction:'Hay un punto en el centro del lienzo. Escucha la referencia y búscalo.'},
 {step:3,title:'Paso 4 de 4: Recorre un círculo y responde',instruction:'Escucha el recorrido completo de un círculo y responde si es cerrado o abierto.'}
];}
function compareTraces(targetShapes,drawnPoints,tolerance=24){
 if(!Array.isArray(targetShapes)||!targetShapes.length||!Array.isArray(drawnPoints)||drawnPoints.length<2)return{coverage:0,precision:0,score:0,meanDistance:0};
 const sampleShapes=shapes=>{const pts=[];shapes.forEach(s=>{const p=s.points||[];if(p.length===1){pts.push(p[0]);return;}const segs=p.length-(s.closed?0:1);for(let i=0;i<segs;i++){const a=p[i],b=p[(i+1)%p.length],len=Math.hypot(b[0]-a[0],b[1]-a[1]),n=Math.max(1,Math.ceil(len/4));for(let k=(i===0?0:1);k<=n;k++)pts.push([a[0]+(b[0]-a[0])*k/n,a[1]+(b[1]-a[1])*k/n]);}});return pts;};
 const minToShapes=(pt,shapes)=>{let best=Infinity;shapes.forEach(s=>{const p=s.points||[];if(p.length===1){best=Math.min(best,Math.hypot(pt[0]-p[0][0],pt[1]-p[0][1]));return;}const segs=p.length-(s.closed?0:1);for(let i=0;i<segs;i++)best=Math.min(best,distance(pt,p[i],p[(i+1)%p.length]));});return best;};
 const drawnShapes=[{points:drawnPoints,closed:false}];
 const tPts=sampleShapes(targetShapes),dPts=sampleShapes(drawnShapes);
 if(!tPts.length||!dPts.length)return{coverage:0,precision:0,score:0,meanDistance:0};
 let covered=0,accurate=0,sumDist=0;
 tPts.forEach(p=>{const d=minToShapes(p,drawnShapes);if(d<=tolerance)covered++;sumDist+=d;});
 dPts.forEach(p=>{const d=minToShapes(p,targetShapes);if(d<=tolerance)accurate++;sumDist+=d;});
 const coverage=100*covered/tPts.length,precision=100*accurate/dPts.length,score=(coverage+precision)<=0?0:2*coverage*precision/(coverage+precision);
 return{coverage:Math.round(coverage*10)/10,precision:Math.round(precision*10)/10,score:Math.round(score*10)/10,meanDistance:Math.round((sumDist/(tPts.length+dPts.length))*10)/10};
}
let session;try{session=JSON.parse(localStorage.getItem(KEY));}catch{}if(!session||session.version!==VERSION||!Array.isArray(session.events))session=fresh();
function fresh(){return{schema:1,version:VERSION,id:crypto.randomUUID(),events:[]};}
let origin=performance.now()-(session.events.at(-1)?.t||0),figure,index=0,trial=session.events.reduce((n,e)=>Math.max(n,e.trial||0),0),trialStart=0,answered=false,target=0,ctx,master,timers=[],nodes=new Set(),lastTouch=0;
function record(type,data={}){session.events.push({type,audioVersion:'0.2.0',t:Math.round(performance.now()-origin),trial,seed:figure?.seed,mode:$('mode').value,profile:$('profile').value,level:$('level').value,...data});try{localStorage.setItem(KEY,JSON.stringify(session));}catch{$('status').textContent='Almacenamiento local no disponible. Exporta la sesión antes de cerrar.';}$('stats').textContent=`${session.events.filter(e=>e.type==='answer').length} respuestas · ${session.events.filter(e=>e.type==='figure').length} figuras`}
function say(s){$('status').textContent=s;}
async function activate(){try{if(!ctx){ctx=new(window.AudioContext||window.webkitAudioContext)();master=ctx.createGain();master.gain.value=+$('volume').value;master.connect(ctx.destination);}await ctx.resume();$('badge').textContent='Audio activo';$('start').textContent='Audio activado';return true;}catch{say('No se pudo activar el audio en este navegador.');return false;}}
function stop(){timers.forEach(clearTimeout);timers=[];nodes.forEach(n=>{try{n.stop();}catch{}});nodes.clear();}
function tone(p,kind='vertex',duration=.18,delay=0,quiet=false){if(!ctx||ctx.state!=='running')return;const at=ctx.currentTime+delay,freq=180*Math.pow(4,1-p[1]/450),profile=$('profile').value,pan=ctx.createStereoPanner();pan.pan.value=Math.max(-1,Math.min(1,p[0]/300-1));pan.connect(master);
 const harmonics=profile==='string'?[1,2,3]:kind==='region'?[1,1.25,1.5]:[1];let remaining=harmonics.length;
 harmonics.forEach((h,i)=>{const osc=ctx.createOscillator(),g=ctx.createGain();osc.type=profile==='retro'?'square':profile==='soft'?'sine':'triangle';osc.frequency.value=freq*h;let amp=(quiet?.018:.12)/(i+1)/harmonics.length;if(profile==='retro')amp*=.5;g.gain.setValueAtTime(0,at);g.gain.linearRampToValueAtTime(amp,at+.012);g.gain.exponentialRampToValueAtTime(.0001,at+duration);osc.connect(g);g.connect(pan);osc.start(at);osc.stop(at+duration+.02);nodes.add(osc);osc.onended=()=>{nodes.delete(osc);osc.disconnect();g.disconnect();if(--remaining===0)pan.disconnect();};});}
// Spatial pitch is reserved for position; separate short markers carry structure.
function cue(p,kind,delay=0){
 const patterns={start:[660],corner:[1100],bend:[820],turn:[880,660],end:[440,330],closed:[660,880,660]};
 const partials={start:[[1,0.74],[2,0.18],[4,0.08]],corner:[[1,0.68],[2.76,0.22],[5.4,0.10]],bend:[[1,0.7],[2,0.3]],turn:[[1,0.7],[2,0.3]],end:[[1,0.74],[2,0.18],[4,0.08]],closed:[[1,0.60],[2,0.25],[3.01,0.15]]};
 if(!ctx||ctx.state!=='running')return;
 const ratios=partials[kind]||partials.corner;
 (patterns[kind]||patterns.corner).forEach((hz,i)=>{const at=ctx.currentTime+delay+i*.09,pan=ctx.createStereoPanner();pan.pan.value=Math.max(-1,Math.min(1,p[0]/300-1));pan.connect(master);let rem=ratios.length;ratios.forEach(([r,w])=>{const o=ctx.createOscillator(),g=ctx.createGain();o.type='sine';o.frequency.value=hz*r;g.gain.setValueAtTime(0,at);g.gain.linearRampToValueAtTime(.13*w,at+.006);g.gain.exponentialRampToValueAtTime(.0001,at+.065);o.connect(g);g.connect(pan);o.start(at);o.stop(at+.075);nodes.add(o);o.onended=()=>{nodes.delete(o);o.disconnect();g.disconnect();if(--rem===0)pan.disconnect();};});});
}
function pathDuration(points){let length=0;for(let i=1;i<points.length;i++)length+=Math.hypot(points[i][0]-points[i-1][0],points[i][1]-points[i-1][1]);return Math.max(.18,length/180*+$('speed').value);}
function glide(points,delay=0){
 const duration=pathDuration(points);if(!ctx||ctx.state!=='running')return duration;
 const at=ctx.currentTime+delay,pan=ctx.createStereoPanner(),profile=$('profile').value,harmonics=profile==='string'?[1,2,3]:[1];pan.connect(master);let remaining=harmonics.length,total=0;const lengths=[0];for(let i=1;i<points.length;i++){total+=Math.hypot(points[i][0]-points[i-1][0],points[i][1]-points[i-1][1]);lengths.push(total);}
 points.forEach((p,i)=>{const t=at+duration*lengths[i]/(total||1),x=Math.max(-1,Math.min(1,p[0]/300-1));if(i)pan.pan.linearRampToValueAtTime(x,t);else pan.pan.setValueAtTime(x,t);});
 harmonics.forEach((h,i)=>{const o=ctx.createOscillator(),g=ctx.createGain();o.type=profile==='retro'?'square':profile==='string'?'triangle':'sine';points.forEach((p,j)=>{const hz=180*Math.pow(4,1-p[1]/450)*h,t=at+duration*lengths[j]/(total||1);if(j)o.frequency.exponentialRampToValueAtTime(hz,t);else o.frequency.setValueAtTime(hz,t);});const amp=(profile==='retro'?.035:.08)/(i+1)/harmonics.length;g.gain.setValueAtTime(0,at);g.gain.linearRampToValueAtTime(amp,at+.025);g.gain.setValueAtTime(amp,at+duration-.035);g.gain.linearRampToValueAtTime(0,at+duration);o.connect(g);g.connect(pan);o.start(at);o.stop(at+duration+.01);nodes.add(o);o.onended=()=>{nodes.delete(o);o.disconnect();g.disconnect();if(--remaining===0)pan.disconnect();};});return duration;
}
function line(e,delay=0){cue(e.a,'start',delay);const duration=glide([e.a,e.b],delay+.15);cue(e.b,'end',delay+.15+duration);return duration+.4;}
function curveCues(points,delay){
 let walked=0,accum=0;const secondsPerUnit=+$('speed').value/180;
 for(let i=1;i<points.length-1;i++){const a=points[i-1],b=points[i],c=points[i+1],u=[b[0]-a[0],b[1]-a[1]],v=[c[0]-b[0],c[1]-b[1]];walked+=Math.hypot(...u);const angle=Math.atan2(u[0]*v[1]-u[1]*v[0],u[0]*v[0]+u[1]*v[1]);accum+=Math.abs(angle);const reversal=u[0]*v[0]<0||u[1]*v[1]<0;if(reversal||accum>=Math.PI/6){cue(b,reversal?'turn':'bend',delay+walked*secondsPerUnit);accum=0;}}
}
function contour(shape,delay=0){const points=shape.closed?[...shape.points,shape.points[0]]:shape.points;cue(points[0],'start',delay);let t=delay+.18;
 if(shape.curve){curveCues(points,t);t+=glide(points,t);}else{for(let i=1;i<points.length;i++){t+=glide([points[i-1],points[i]],t);if(i<points.length-1){cue(points[i],'corner',t+.04);t+=.24;}}}
 cue(points.at(-1),shape.closed?'closed':'end',t+.06);return t-delay+.5;
}
function elements(){return $('level').value==='edge'?figure.edges.filter((e,i,all)=>!figure.shapes[e.shape].curve||all.findIndex(x=>x.shape===e.shape)===i):$('level').value==='vertex'?figure.vertices:figure.regions;}
function render(){const svg=$('canvas');svg.replaceChildren();if($('hide').checked)return;const ns='http://www.w3.org/2000/svg';figure.shapes.forEach(s=>{const p=document.createElementNS(ns,'path');p.setAttribute('d','M'+s.points.map(p=>p.join(',')).join(' L')+(s.closed?' Z':''));svg.append(p);});const el=elements()[index];if(el){if(el.a){const p=document.createElementNS(ns,'path');p.setAttribute('d',`M${el.a} L${el.b}`);p.setAttribute('class','focus');svg.append(p);}else{const c=document.createElementNS(ns,'circle');c.setAttribute('cx',el.p[0]);c.setAttribute('cy',el.p[1]);c.setAttribute('r',9);c.setAttribute('class','marker');svg.append(c);}}}
async function play(){if(!await activate())return;stop();const e=elements()[index];if(!e){say('No hay elementos de este tipo en esta figura.');return;}if(e.a&&figure.shapes[e.shape]?.curve)contour(figure.shapes[e.shape]);else if(e.a)line(e);else tone(e.p,$('level').value,.4);record('listen',{index});say(`Elemento ${index+1} de ${elements().length}.`);render();}
function move(delta){index=(index+delta+elements().length)%Math.max(1,elements().length);play();}
function newFigure(){stop();const bytes=new Uint32Array(1);crypto.getRandomValues(bytes);let family=$('family').value;if($('mode').value==='hunt'&&family==='curve')family='triangle';figure=makeFigure(bytes[0],family);if($('mode').value==='hunt'&&!figure.vertices.length)figure=makeFigure(bytes[0],'quad');trial++;trialStart=performance.now();index=0;answered=false;target=Math.floor(random(figure.seed+1)()*Math.max(1,figure.vertices.length));if($('mode').value==='hunt')$('level').value='vertex';$('figureId').textContent=`#${figure.seed.toString(16).slice(0,6)}`;$('feedback').textContent='';$('effort').value='';render();activity();record('figure',{geometry:figure,speed:+$('speed').value,hidden:$('hide').checked});say('Nueva figura preparada. Escucha un elemento o recorre su contorno.');}
function answer(value,expected){if(answered)return;answered=true;const correct=value===expected;record('answer',{value,expected,correct,elapsed:Math.round(performance.now()-trialStart)});$('feedback').textContent=correct?'Correcto. Puedes seguir explorando o pasar a otra figura.':`Aún no. ${$('mode').value==='hunt'?`El objetivo era el vértice ${target+1}.`:`La figura es ${figure.closed?'cerrada':'abierta'}.`} Puedes volver a escuchar.`;$('answers').querySelectorAll('[data-answer]').forEach(b=>b.disabled=true);tone([300,correct?100:350],'region',.35);}
function button(label,fn,isAnswer=false){const b=document.createElement('button');b.textContent=label;b.onclick=fn;if(isAnswer)b.dataset.answer='true';$('answers').append(b);}
function activity(){const mode=$('mode').value;$('challenge').hidden=mode==='free';$('hint').hidden=mode!=='learn';$('answers').replaceChildren();if(mode==='hunt'){$('question').textContent='Encuentra el vértice que suena como el objetivo.';button('Escuchar objetivo',async()=>{await activate();stop();tone(figure.vertices[target].p,'vertex',.4);record('target');});button('Elegir este vértice',()=>{if($('level').value!=='vertex'){say('Selecciona la granularidad Vértices antes de responder.');return;}answer(index,target);},true);}else{$('question').textContent='¿Todos los contornos de esta figura están cerrados?';button('Sí, cerrados',()=>answer(true,figure.closed),true);button('No, hay un trazo abierto',()=>answer(false,figure.closed),true);}}
$('start').onclick=async()=>{if(await activate()){tone([300,225]);say('Audio listo. Escucha la guía o comienza a explorar.');}};
$('prev').onclick=()=>move(-1);$('next').onclick=()=>move(1);$('play').onclick=play;$('stop').onclick=()=>{stop();say('Audio detenido.');};$('new').onclick=newFigure;
$('trace').onclick=async()=>{if(!await activate())return;stop();let offset=0;figure.shapes.forEach(s=>{offset+=contour(s,offset)+.35;});record('trace');say('Inicio: un pulso. Esquina: clic y pausa. Curva: campanas de giro. Cierre: tres notas. Final abierto: dos notas descendentes.');};
$('demo').onclick=async()=>{if(!await activate())return;stop();[[80,225],[520,225],[300,70],[300,380]].forEach((p,i)=>tone(p,'vertex',.5,i*.8));timers.push(setTimeout(()=>line({a:[100,350],b:[500,90]}),3400));say('Guía: izquierda, derecha, arriba, abajo; después una diagonal ascendente.');record('guide');};
$('level').onchange=()=>{stop();index=0;render();record('level');say(`${elements().length} elementos disponibles.`);};
['mode','family'].forEach(id=>$(id).onchange=newFigure);$('hide').onchange=()=>{render();record('visibility',{hidden:$('hide').checked});};$('profile').onchange=()=>{stop();record('profile');say('Perfil cambiado. La posición conserva el mismo significado.');};$('speed').onchange=()=>{stop();record('speed',{speed:+$('speed').value});};$('volume').oninput=()=>{if(master)master.gain.value=+$('volume').value;};
$('hint').onclick=()=>{record('hint');$('feedback').textContent=`Pista: ${figure.shapes.length} contorno(s), ${figure.vertices.length} vértices definidos. Busca si el recorrido vuelve al inicio.`;};
$('rate').onclick=()=>{if(!$('effort').value){say('Elige primero una valoración del esfuerzo.');return;}record('rating',{effort:+$('effort').value});say('Valoración guardada.');};
$('export').onclick=()=>{record('export');const blob=new Blob([JSON.stringify(session,null,2)],{type:'application/json'}),url=URL.createObjectURL(blob),a=document.createElement('a');a.href=url;a.download=`formas-${session.id}.json`;a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);say('Sesión exportada. Puedes compartir el archivo cuando quieras.');};
$('reset').onclick=()=>{if(!confirm('¿Iniciar otra sesión? Exporta primero si quieres conservar la actual.'))return;stop();session=fresh();origin=performance.now();trial=0;newFigure();};
let dragging=false;$('canvas').addEventListener('pointerdown',async e=>{dragging=true;$('canvas').setPointerCapture(e.pointerId);await activate();explore(e);});$('canvas').addEventListener('pointermove',e=>{if(dragging)explore(e);});['pointerup','pointercancel','lostpointercapture'].forEach(type=>$('canvas').addEventListener(type,()=>{dragging=false;}));
function explore(e){if(performance.now()-lastTouch<65)return;lastTouch=performance.now();const rect=$('canvas').getBoundingClientRect(),p=[(e.clientX-rect.left)/rect.width*600,(e.clientY-rect.top)/rect.height*450];const lv=$('level').value;let best=Infinity,found=-1;elements().forEach((el,i)=>{const d=el.a?(figure.shapes[el.shape].curve?Math.min(...figure.edges.filter(x=>x.shape===el.shape).map(x=>distance(p,x.a,x.b))):distance(p,el.a,el.b)):Math.hypot(p[0]-el.p[0],p[1]-el.p[1]);if(d<best){best=d;found=i;}});if(best<35){index=found;const el=elements()[index];tone(lv==='vertex'?el.p:p,lv,.09,0,best>12);render();}record('touch',{x:Math.round(p[0]),y:Math.round(p[1]),near:best<35?found:null});}
document.addEventListener('visibilitychange',()=>{if(document.hidden){stop();dragging=false;}});newFigure();
