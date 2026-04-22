import pandas as pd
import matplotlib.pyplot as plt

# Cargar los datos del benchmark
df = pd.read_csv('resultados/speedup.csv')

plt.figure(figsize=(8, 5))
plt.plot(df['Threads'], df['SpeedUp'], marker='o', linestyle='-', color='b', label='Speed-Up Obtenido')
plt.plot(df['Threads'], df['Threads'], linestyle='--', color='gray', label='Speed-Up Ideal (Lineal)')

plt.title('Análisis de Strong Scaling - Modelo SIR 2D')
plt.xlabel('Número de Cores (Threads)')
plt.ylabel('Speed-Up')
plt.xticks(df['Threads'])
plt.legend()
plt.grid(True)
plt.savefig('resultados/grafica_speedup.png')
print("Gráfica guardada en resultados/grafica_speedup.png")