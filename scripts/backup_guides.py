"""Conserva PDFs y genera un respaldo verificable. No elimina los originales."""
from pathlib import Path
import argparse, hashlib, json, shutil, datetime
p=argparse.ArgumentParser();p.add_argument('--source',type=Path,default=Path.home()/'.alicorp-wms/guias');p.add_argument('--legacy',type=Path);p.add_argument('--backup-root',type=Path,default=Path.home()/'.alicorp-wms/backups');a=p.parse_args()
a.source.mkdir(parents=True,exist_ok=True)
def digest(path): return hashlib.sha256(path.read_bytes()).hexdigest()
if a.legacy:
 for source in a.legacy.glob('GRR-*.pdf'):
  if source.is_symlink(): raise RuntimeError('No se admiten enlaces simbólicos')
  target=a.source/source.name
  if target.exists() and digest(source)!=digest(target): raise RuntimeError('Conflicto histórico: '+source.name)
  if not target.exists(): shutil.copy2(source,target)
files=list(a.source.glob('GRR-*.pdf'))
if not files: raise RuntimeError('No hay guías que respaldar')
snapshot=a.backup_root/datetime.datetime.now().strftime('%Y%m%d-%H%M%S-%f');snapshot.mkdir(parents=True)
manifest={}
for source in files:
 target=snapshot/source.name;shutil.copy2(source,target)
 if digest(source)!=digest(target): raise RuntimeError('Verificación fallida: '+source.name)
 manifest[source.name]=digest(target)
(snapshot/'sha256.json').write_text(json.dumps(manifest,indent=2),encoding='utf-8')
print(json.dumps({'directory':str(a.source),'backup':str(snapshot),'verifiedFiles':len(manifest)}))
