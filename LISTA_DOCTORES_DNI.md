# Lista de Doctores con DNI Aleatorios

## 📋 Todos los Doctores por Especialidad

### 1. Medicina General
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 45678123 | Dra. Gloria Bolaños | 100001 |
| 52847396 | Dr. Miguel Gozar | 100002 |

### 2. Pediatría
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 75648123 | Dr. Carlos Ramírez | 100003 |
| 70123984 | Dra. Ana Cabrera | 100004 |

### 3. Medicina Interna
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 61234789 | Dra. Gloria Rodríguez | 100005 |
| 58763421 | Dr. Héctor Salvatierra | 100006 |

### 4. Ginecología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 42789365 | Dr. Carlos Rodríguez | 100007 |
| 53698741 | Dra. Laura Velarde | 100008 |

### 5. Obstetricia
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 68741235 | Lic. María Palacín | 100009 |
| 71236589 | Lic. Manuel Osorio | 100010 |

### 6. Otorrinolaringología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 47852369 | Dr. Mario Vega | 100011 |
| 59874123 | Dr. Ricardo Montes | 100012 |

### 7. Oftalmología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 63214587 | Dr. José Ramírez | 100013 |
| 74123698 | Dr. Tomás Molina | 100014 |

### 8. Odontología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 56987412 | Dr. Luis Cabrera | 100015 |
| 48765123 | Dr. Pedro Barzola | 100016 |

### 9. Psicología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 69874523 | Lic. Rosa Llerena | 100017 |
| 51236987 | Lic. Juan Mathías | 100018 |

### 10. Psiquiatría
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 72589631 | Dr. Fernando Naveda | 100019 |
| 65874129 | Dra. Elena Salazar | 100020 |

### 11. Neurología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 58963214 | Dr. Roberto Málaga | 100021 |
| 47123658 | Dr. Raúl Julca | 100022 |

### 12. Medicina Física y Rehabilitación
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 73214896 | Dr. Jorge Camargo | 100023 |
| 64789523 | Dr. Víctor Rodríguez | 100024 |

### 13. Nutrición
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 51478963 | Lic. Sofía Lucicch | 100025 |
| 69852314 | Lic. Mónica Rengifo | 100026 |

### 14. Cardiología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 72369854 | Dr. Julio Pintado | 100027 |
| 58741236 | Dr. Andrés Llerena | 100028 |

### 15. Cirugía Cardiovascular
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 46987532 | Dr. Jorge Valverde | 100029 |
| 75896321 | Dr. Héctor Córdova | 100030 |

### 16. Neumología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 63258741 | Dr. Alberto Yabar | 100031 |
| 54789632 | Dr. Sergio Palomino | 100032 |

### 17. Gastroenterología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 71236548 | Dr. Víctor Rodríguez | 100033 |
| 68523147 | Dr. Pablo Salvatte | 100034 |

### 18. Reumatología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 49876532 | Dr. Esteban Camargo | 100035 |
| 57412369 | Dr. Ricardo Mendoza | 100036 |

### 19. Traumatología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 74125896 | Dr. Walter Matta | 100037 |
| 62587413 | Dr. Raúl Dueñas | 100038 |

### 20. Cirugía General
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 53698742 | Dr. Mario Delgado | 100039 |
| 69874125 | Dr. Felipe Vásquez | 100040 |

### 21. Urología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 48523697 | Dr. Ricardo Lllana | 100041 |
| 76541238 | Dr. Gustavo Lazo | 100042 |

### 22. Dermatología
| DNI | Doctor | Colegiatura |
|-----|--------|-------------|
| 51963847 | Dr. Juan Silupu | 100043 |
| 67852394 | Dr. Martín Cruz | 100044 |

---

## 📊 Resumen

- **Total Especialidades**: 22
- **Total Doctores**: 44
- **DNI**: Aleatorios de 8 dígitos
- **Colegiaturas**: 100001 - 100044
- **Todos tienen datos completos**: nombre, apellido, celular, dirección, correo

---

## 🔍 Búsqueda Rápida por DNI

Para buscar rápidamente un doctor en el sistema:

```
http://localhost:8080/panelAdmin/citas/buscar?searchTerm=[DNI]
```

Ejemplo:
```
http://localhost:8080/panelAdmin/citas/buscar?searchTerm=45678123
```

---

## ✅ Archivo SQL

**Ubicación**: `INSERT_DOCTORES_CORREGIDO.sql`

**Correcciones aplicadas**:
- ✅ DNI aleatorios de 8 dígitos (no secuenciales)
- ✅ Tipo de documento 'DNI' sin comillas extras
- ✅ Evita error de VARCHAR(3)
- ✅ No rompe datos existentes
- ✅ Usa `ON CONFLICT DO NOTHING` para evitar duplicados
