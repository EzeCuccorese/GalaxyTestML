class SolarVisualizer {
  constructor(canvasId) {
    this.canvas = document.getElementById(canvasId);
    this.ctx = this.canvas.getContext('2d');
    
    this.planets = [
      { name: 'Ferengi', distance: 500, angularSpeedDeg: -1, color: '#00f3ff', radius: 8 },
      { name: 'Betasoide', distance: 2000, angularSpeedDeg: -3, color: '#d946ef', radius: 11 },
      { name: 'Vulcano', distance: 1000, angularSpeedDeg: 5, color: '#ff4d4d', radius: 9 }
    ];

    this.currentDay = 0;
    this.collinearTolerance = 1e-3;

    // Handle high DPI crisp rendering
    this.resize();
    window.addEventListener('resize', () => this.resize());
  }

  resize() {
    if (!this.canvas) return;
    const rect = this.canvas.getBoundingClientRect();
    const dpr = window.devicePixelRatio || 1;
    this.canvas.width = rect.width * dpr;
    this.canvas.height = rect.height * dpr;
    this.draw(this.currentDay);
  }

  getPlanetPosition(planet, day) {
    const angleDeg = (planet.angularSpeedDeg * day) % 360.0;
    const angleRad = (angleDeg * Math.PI) / 180.0;
    return {
      name: planet.name,
      x: planet.distance * Math.cos(angleRad),
      y: planet.distance * Math.sin(angleRad),
      color: planet.color,
      radius: planet.radius,
      distance: planet.distance
    };
  }

  calculateWeather(positions) {
    const p1 = positions[0];
    const p2 = positions[1];
    const p3 = positions[2];

    const crossPlanets = (p2.x - p1.x) * (p3.y - p1.y) - (p2.y - p1.y) * (p3.x - p1.x);
    const isCollinearPlanets = Math.abs(crossPlanets) <= 50; // visual tolerance

    if (isCollinearPlanets) {
      const crossSun = p1.x * p2.y - p1.y * p2.x;
      const isCollinearSun = Math.abs(crossSun) <= 100;
      if (isCollinearSun) {
        return { type: 'SEQUIA', label: 'DROUGHT (Sequía)', color: '#ffb703', icon: '☀️' };
      }
      return { type: 'OPTIMO', label: 'OPTIMAL (Condiciones Óptimas)', color: '#06b6d4', icon: '⚡' };
    }

    const perimeter = Math.hypot(p1.x - p2.x, p1.y - p2.y) +
                      Math.hypot(p2.x - p3.x, p2.y - p3.y) +
                      Math.hypot(p3.x - p1.x, p3.y - p1.y);

    const c1 = p1.x * p2.y - p1.y * p2.x;
    const c2 = p2.x * p3.y - p2.y * p3.x;
    const c3 = p3.x * p1.y - p3.y * p1.x;

    const sunInside = (c1 >= -1e-3 && c2 >= -1e-3 && c3 >= -1e-3) ||
                      (c1 <= 1e-3 && c2 <= 1e-3 && c3 <= 1e-3);

    if (sunInside) {
      return { type: 'LLUVIA', label: 'RAIN (Lluvia)', color: '#3b82f6', perimeter: perimeter, icon: '🌧️' };
    }

    return { type: 'NORMAL', label: 'NORMAL', color: '#94a3b8', icon: '🌌' };
  }

  draw(day) {
    this.currentDay = day;
    const ctx = this.ctx;
    const w = this.canvas.width;
    const h = this.canvas.height;

    ctx.clearRect(0, 0, w, h);

    const centerX = w / 2;
    const centerY = h / 2;
    // Max orbital radius is 2000 km. Standard scale fits radius 2200 comfortably.
    const scale = Math.min(w, h) / 4600;

    const toCanvasX = (x) => centerX + x * scale;
    const toCanvasY = (y) => centerY - y * scale;

    // Draw background starfield grid
    this.drawGrid(ctx, w, h, centerX, centerY);

    // Get positions
    const positions = this.planets.map(p => this.getPlanetPosition(p, day));
    const weather = this.calculateWeather(positions);

    // Draw Orbit Rings
    this.planets.forEach(p => {
      ctx.beginPath();
      ctx.arc(centerX, centerY, p.distance * scale, 0, Math.PI * 2);
      ctx.strokeStyle = 'rgba(255, 255, 255, 0.08)';
      ctx.lineWidth = 1.5;
      ctx.setLineDash([6, 6]);
      ctx.stroke();
      ctx.setLineDash([]);
    });

    // Draw Alignment Line or Triangle
    const p1 = positions[0], p2 = positions[1], p3 = positions[2];
    const cP1 = { x: toCanvasX(p1.x), y: toCanvasY(p1.y) };
    const cP2 = { x: toCanvasX(p2.x), y: toCanvasY(p2.y) };
    const cP3 = { x: toCanvasX(p3.x), y: toCanvasY(p3.y) };

    if (weather.type === 'SEQUIA' || weather.type === 'OPTIMO') {
      // Draw Collinear line extending across canvas
      ctx.beginPath();
      ctx.moveTo(cP1.x, cP1.y);
      ctx.lineTo(cP2.x, cP2.y);
      ctx.lineTo(cP3.x, cP3.y);
      ctx.strokeStyle = weather.color;
      ctx.lineWidth = 3;
      ctx.shadowColor = weather.color;
      ctx.shadowBlur = 15;
      ctx.stroke();
      ctx.shadowBlur = 0;
    } else {
      // Draw Triangle
      ctx.beginPath();
      ctx.moveTo(cP1.x, cP1.y);
      ctx.lineTo(cP2.x, cP2.y);
      ctx.lineTo(cP3.x, cP3.y);
      ctx.closePath();

      if (weather.type === 'LLUVIA') {
        ctx.fillStyle = 'rgba(59, 130, 246, 0.25)';
        ctx.strokeStyle = '#60a5fa';
        ctx.lineWidth = 2.5;
        ctx.shadowColor = '#3b82f6';
        ctx.shadowBlur = 20;
      } else {
        ctx.fillStyle = 'rgba(148, 163, 184, 0.06)';
        ctx.strokeStyle = 'rgba(148, 163, 184, 0.3)';
        ctx.lineWidth = 1.5;
        ctx.shadowBlur = 0;
      }
      ctx.fill();
      ctx.stroke();
      ctx.shadowBlur = 0;
    }

    // Draw Lines from Sun to Planets for visual orientation
    positions.forEach(p => {
      ctx.beginPath();
      ctx.moveTo(centerX, centerY);
      ctx.lineTo(toCanvasX(p.x), toCanvasY(p.y));
      ctx.strokeStyle = 'rgba(255, 255, 255, 0.05)';
      ctx.lineWidth = 1;
      ctx.stroke();
    });

    // Draw Sun at (0,0)
    const sunRadius = 18 * (window.devicePixelRatio || 1);
    const sunGradient = ctx.createRadialGradient(centerX, centerY, 2, centerX, centerY, sunRadius * 2);
    sunGradient.addColorStop(0, '#fff7ed');
    sunGradient.addColorStop(0.3, '#f59e0b');
    sunGradient.addColorStop(0.7, '#d97706');
    sunGradient.addColorStop(1, 'rgba(217, 119, 6, 0)');

    ctx.beginPath();
    ctx.arc(centerX, centerY, sunRadius * 1.8, 0, Math.PI * 2);
    ctx.fillStyle = sunGradient;
    ctx.fill();

    ctx.beginPath();
    ctx.arc(centerX, centerY, sunRadius * 0.7, 0, Math.PI * 2);
    ctx.fillStyle = '#fbbf24';
    ctx.shadowColor = '#f59e0b';
    ctx.shadowBlur = 25;
    ctx.fill();
    ctx.shadowBlur = 0;

    // Sun Label
    ctx.font = '600 12px Inter, sans-serif';
    ctx.fillStyle = '#fbbf24';
    ctx.textAlign = 'center';
    ctx.fillText('SUN (0,0)', centerX, centerY + sunRadius + 14);

    // Draw Planets
    positions.forEach(p => {
      const cx = toCanvasX(p.x);
      const cy = toCanvasY(p.y);
      const r = p.radius * (window.devicePixelRatio || 1);

      // Outer Glow
      ctx.beginPath();
      ctx.arc(cx, cy, r * 1.8, 0, Math.PI * 2);
      ctx.fillStyle = p.color;
      ctx.globalAlpha = 0.25;
      ctx.fill();
      ctx.globalAlpha = 1.0;

      // Planet Body
      ctx.beginPath();
      ctx.arc(cx, cy, r, 0, Math.PI * 2);
      ctx.fillStyle = p.color;
      ctx.shadowColor = p.color;
      ctx.shadowBlur = 12;
      ctx.fill();
      ctx.shadowBlur = 0;

      // Planet Name & Coordinates Label
      ctx.font = '500 11px Inter, sans-serif';
      ctx.fillStyle = '#e2e8f0';
      ctx.textAlign = 'center';
      ctx.fillText(`${p.name}`, cx, cy - r - 8);

      ctx.font = '400 10px Inter, monospace';
      ctx.fillStyle = 'rgba(226, 232, 240, 0.6)';
      ctx.fillText(`(${Math.round(p.x)}, ${Math.round(p.y)})`, cx, cy + r + 14);
    });

    return weather;
  }

  drawGrid(ctx, w, h, cx, cy) {
    ctx.strokeStyle = 'rgba(255, 255, 255, 0.02)';
    ctx.lineWidth = 1;
    const step = 60 * (window.devicePixelRatio || 1);

    for (let x = cx % step; x < w; x += step) {
      ctx.beginPath();
      ctx.moveTo(x, 0);
      ctx.lineTo(x, h);
      ctx.stroke();
    }

    for (let y = cy % step; y < h; y += step) {
      ctx.beginPath();
      ctx.moveTo(0, y);
      ctx.lineTo(w, y);
      ctx.stroke();
    }
  }
}
