"""Read unmodified source/native pixels, compare visible text ink at annotated anchors.

This measures selected glyph bounding boxes, not full UI similarity. Native top
system inset is read from the Home scroll viewport; source status inset is 36px.
"""
import argparse,json,re,xml.etree.ElementTree as ET
from pathlib import Path
import cv2,numpy as np

parser=argparse.ArgumentParser();parser.add_argument('--current',default='docs/runtime-screenshots/ui-v3-geometry/reference');parser.add_argument('--output',default='docs/runtime-screenshots/ui-v3-geometry/geometry-measurements.json');args=parser.parse_args()
board=cv2.imread('docs/design-references-v3/01_primary_navigation.png')
anchors=[('home','brand','校伴',(47,141,50,25),35),('home','greeting','早上好，林小满',(48,178,147,24),35),('home','search','搜索校园里的新鲜事',(85,243,172,17),35),('home','banner','让校园里的\n连接更可靠',(67,294,103,51),35),('home','quick-title','校园帖子',(59,430,65,16),35),('home','section','校园动态',(48,522,77,20),35),('discover','title','发现',(375,144,63,29),360),('profile','name','林小满',(1443,185,82,24),1339),('profile','rating','合作评价',(1364,349,73,19),1339)]
def ink(image,rect):
    x,y,w,h=rect;roi=image[y:y+h,x:x+w];mask=(roi.max(axis=2)<200).astype(np.uint8);ys,xs=np.nonzero(mask)
    if not len(xs):raise ValueError('No foreground pixels at anchor')
    return [int(x+xs.min()),int(y+ys.min()),int(xs.max()-xs.min()+1),int(ys.max()-ys.min()+1)]
def native(root,page,text):
    image=cv2.imread(str(root/(page+'.png')));tree=ET.parse(root/(page+'.xml'))
    node=next(n for n in tree.iter('node') if n.get('text')==text)
    a,b,c,d=map(int,re.findall(r'\d+',node.get('bounds')))
    return [round(v/3,2) for v in ink(image,(a,b,c-a,d-b))]
def top_inset(root):
    tree=ET.parse(root/'home.xml');node=next(n for n in tree.iter('node') if n.get('scrollable')=='true')
    return int(re.findall(r'\d+',node.get('bounds'))[1])/3
previous=Path('docs/runtime-screenshots/ui-v3-details/reference');current=Path(args.current)
before_inset,after_inset=top_inset(previous),top_inset(current);source_inset=36*1.2
rows=[]
for page,key,text,rect,ox in anchors:
    box=ink(board,rect)
    source=[round((box[0]-ox)*1.2,2),round((box[1]-98)*1.2-source_inset,2),round(box[2]*1.2,2),round(box[3]*1.2,2)]
    old,new=native(previous,page,text),native(current,page,text);old[1]-=before_inset;new[1]-=after_inset
    rows.append({'page':page,'anchor':key,'source_annotation_px':rect,'source_app_dp':source,'before_app_dp':old,'after_app_dp':new,'before_delta_dp':[round(x-y,2) for x,y in zip(old,source)],'after_delta_dp':[round(x-y,2) for x,y in zip(new,source)]})
out=Path(args.output);out.parent.mkdir(exist_ok=True,parents=True)
out.write_text(json.dumps({'scope':'Nine annotated visible-text bounds on primary board at 360dp; no full-page percent score.','coordinate_order':['x','y_relative_to_app_top','ink_width','ink_height'],'source_status_dp':source_inset,'before_status_dp':before_inset,'after_status_dp':after_inset,'anchors':rows},ensure_ascii=False,indent=2),encoding='utf-8')
for r in rows:print(r['page'],r['anchor'],'before',r['before_delta_dp'],'after',r['after_delta_dp'])
