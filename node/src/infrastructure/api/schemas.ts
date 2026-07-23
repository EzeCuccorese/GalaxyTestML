import { z } from 'zod';

export const climaQuerySchema = z.object({
  dia: z.coerce
    .number({ invalid_type_error: 'El parámetro dia debe ser un número' })
    .int('El parámetro dia debe ser un número entero')
    .min(0, 'El parámetro dia debe ser mayor o igual a 0'),
});
