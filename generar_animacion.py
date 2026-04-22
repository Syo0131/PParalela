from PIL import Image
import os
import glob

# Rutas de las carpetas de imágenes
sec_dir = 'resultados/imagenes/sec/'
par_dir = 'resultados/imagenes/par/'

# Buscar los frames generados
frames_sec = sorted(glob.glob(os.path.join(sec_dir, 'frame_*.png')))
frames_par = sorted(glob.glob(os.path.join(par_dir, 'frame_*.png')))

gif_frames = []

print("Procesando imágenes para side-by-side...")
# Crear side-by-side
for sec_file, par_file in zip(frames_sec, frames_par):
    img_sec = Image.open(sec_file)
    img_par = Image.open(par_file)
    
    # Crear imagen combinada (ancho x2)
    combo = Image.new('RGB', (img_sec.width + img_par.width, img_sec.height))
    combo.paste(img_sec, (0, 0))
    combo.paste(img_par, (img_sec.width, 0))
    
    gif_frames.append(combo)

# Guardar como GIF animado
if gif_frames:
    gif_frames[0].save('resultados/animacion_brote.gif', 
                       save_all=True, 
                       append_images=gif_frames[1:], 
                       duration=100, # 100 ms por frame
                       loop=0)
    print("GIF creado con éxito en resultados/animacion_brote.gif")
else:
    print("No se encontraron imágenes para animar.")