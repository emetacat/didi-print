import{h as e,w as s,u as o}from"./apiResult-u9HNBqm3.js";function p(t={}){const{page:r=1,size:a=10,keyword:n=""}=t,i=new URLSearchParams({page:r,size:a,...n?{q:n}:{}});return e.get(`/v1/printers?${i.toString()}`).then(s)}function h(t,r){return e.put(`/v1/printers/${t}`,r).then(o)}export{p as f,h as u};
//# sourceMappingURL=printerService-B1Uj75se.js.map
