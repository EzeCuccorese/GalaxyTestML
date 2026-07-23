document.addEventListener('DOMContentLoaded', () => {
  // 1. Initialize Visualizer
  const visualizer = new SolarVisualizer('solarCanvas');

  // UI Elements
  const daySlider = document.getElementById('daySlider');
  const dayDisplayBadge = document.getElementById('dayDisplayBadge');
  const playBtn = document.getElementById('playBtn');
  const playIcon = document.getElementById('playIcon');
  const playText = document.getElementById('playText');
  const resetBtn = document.getElementById('resetBtn');
  const speedSelect = document.getElementById('speedSelect');

  const weatherBanner = document.getElementById('weatherBanner');
  const weatherIcon = document.getElementById('weatherIcon');
  const weatherTitle = document.getElementById('weatherTitle');
  const weatherSub = document.getElementById('weatherSub');
  const perimeterBadge = document.getElementById('perimeterBadge');

  const backendSelect = document.getElementById('backendSelect');
  const apiDayInput = document.getElementById('apiDayInput');
  const fetchWeatherBtn = document.getElementById('fetchWeatherBtn');
  const fetchStatBtn = document.getElementById('fetchStatBtn');
  const jsonOutput = document.getElementById('jsonOutput');

  // Animation State
  let isPlaying = false;
  let animationId = null;

  // 2. Day & Animation Logic
  function updateDay(day) {
    day = parseInt(day, 10);
    daySlider.value = day;
    apiDayInput.value = day;
    dayDisplayBadge.textContent = `Day: ${day}`;

    const weather = visualizer.draw(day);
    updateWeatherUI(weather);
  }

  function updateWeatherUI(weather) {
    weatherIcon.textContent = weather.icon;
    weatherTitle.textContent = weather.label;
    weatherBanner.style.borderColor = weather.color;
    weatherBanner.style.boxShadow = `0 0 20px ${weather.color}33`;

    if (weather.type === 'LLUVIA') {
      weatherSub.textContent = 'Planets form triangle enclosing the Sun';
      perimeterBadge.textContent = `Perimeter: ${Math.round(weather.perimeter)} km`;
    } else if (weather.type === 'SEQUIA') {
      weatherSub.textContent = 'All 3 planets & Sun aligned in collinear line';
      perimeterBadge.textContent = 'Perimeter: 0 km';
    } else if (weather.type === 'OPTIMO') {
      weatherSub.textContent = 'Planets aligned in collinear line (Sun not included)';
      perimeterBadge.textContent = 'Perimeter: 0 km';
    } else {
      weatherSub.textContent = 'Standard orbital alignment';
      perimeterBadge.textContent = '';
    }
  }

  function tick() {
    if (!isPlaying) return;
    let currentDay = parseInt(daySlider.value, 10);
    const speed = parseInt(speedSelect.value, 10);
    currentDay = (currentDay + speed) % 3651;

    updateDay(currentDay);
    animationId = setTimeout(tick, 100);
  }

  playBtn.addEventListener('click', () => {
    isPlaying = !isPlaying;
    if (isPlaying) {
      playIcon.textContent = '⏸';
      playText.textContent = 'Pause Orbit';
      tick();
    } else {
      playIcon.textContent = '▶';
      playText.textContent = 'Play Orbit';
      if (animationId) clearTimeout(animationId);
    }
  });

  resetBtn.addEventListener('click', () => {
    if (isPlaying) {
      isPlaying = false;
      playIcon.textContent = '▶';
      playText.textContent = 'Play Orbit';
      if (animationId) clearTimeout(animationId);
    }
    updateDay(0);
  });

  daySlider.addEventListener('input', (e) => {
    updateDay(e.target.value);
  });

  // 3. Multi-Backend API Tester Logic
  const BACKEND_URLS = {
    java: 'http://localhost:8082',
    python: 'http://localhost:8000',
    node: 'http://localhost:3001'
  };

  async function queryBackendWeather(day) {
    const target = backendSelect.value;

    if (target === 'js') {
      // Local Client-Side Calculation
      const pos = visualizer.planets.map(p => visualizer.getPlanetPosition(p, day));
      const w = visualizer.calculateWeather(pos);
      const res = {
        dia: day,
        clima: w.type === 'SEQUIA' ? 'sequia' :
               w.type === 'OPTIMO' ? 'condiciones optimas de presion y temperatura' :
               w.type === 'LLUVIA' ? 'lluvia' : 'normal'
      };
      jsonOutput.textContent = JSON.stringify(res, null, 2);
      return;
    }

    const baseUrl = BACKEND_URLS[target];
    jsonOutput.textContent = `// Fetching from ${baseUrl}/clima?dia=${day}...`;

    try {
      const response = await fetch(`${baseUrl}/clima?dia=${day}`);
      if (!response.ok) throw new Error(`HTTP ${response.status} ${response.statusText}`);
      const data = await response.json();
      jsonOutput.textContent = JSON.stringify(data, null, 2);
    } catch (err) {
      // Display graceful offline response with fallback prediction
      const pos = visualizer.planets.map(p => visualizer.getPlanetPosition(p, day));
      const w = visualizer.calculateWeather(pos);
      const fallback = {
        dia: day,
        clima: w.type === 'SEQUIA' ? 'sequia' :
               w.type === 'OPTIMO' ? 'condiciones optimas de presion y temperatura' :
               w.type === 'LLUVIA' ? 'lluvia' : 'normal',
        _note: `Backend '${target.toUpperCase()}' offline on ${baseUrl}. Fallback computed locally.`
      };
      jsonOutput.textContent = JSON.stringify(fallback, null, 2);
    }
  }

  async function queryBackendStats() {
    const target = backendSelect.value;

    if (target === 'js') {
      const stats = compute10YearStats();
      jsonOutput.textContent = JSON.stringify(stats, null, 2);
      return;
    }

    const baseUrl = BACKEND_URLS[target];
    jsonOutput.textContent = `// Fetching from ${baseUrl}/clima/stat...`;

    try {
      const response = await fetch(`${baseUrl}/clima/stat`);
      if (!response.ok) throw new Error(`HTTP ${response.status} ${response.statusText}`);
      const data = await response.json();
      jsonOutput.textContent = JSON.stringify(data, null, 2);
    } catch (err) {
      const stats = compute10YearStats();
      stats._note = `Backend '${target.toUpperCase()}' offline on ${baseUrl}. Statistics computed locally.`;
      jsonOutput.textContent = JSON.stringify(stats, null, 2);
    }
  }

  fetchWeatherBtn.addEventListener('click', () => {
    const day = parseInt(apiDayInput.value, 10) || 0;
    updateDay(day);
    queryBackendWeather(day);
  });

  fetchStatBtn.addEventListener('click', () => {
    queryBackendStats();
  });

  // 4. Compute 10-Year Statistics (3650 Days)
  function compute10YearStats() {
    let droughtDays = 0, droughtPeriods = 0, inDrought = false;
    let rainDays = 0, rainPeriods = 0, inRain = false;
    let optimalDays = 0, optimalPeriods = 0, inOptimal = false;

    let peakPerimeter = 0;
    let peakDay = 0;

    for (let day = 0; day < 3650; day++) {
      const pos = visualizer.planets.map(p => visualizer.getPlanetPosition(p, day));
      const w = visualizer.calculateWeather(pos);

      // Drought
      if (w.type === 'SEQUIA') {
        droughtDays++;
        if (!inDrought) { droughtPeriods++; inDrought = true; }
      } else {
        inDrought = false;
      }

      // Rain
      if (w.type === 'LLUVIA') {
        rainDays++;
        if (!inRain) { rainPeriods++; inRain = true; }
        if (w.perimeter > peakPerimeter) {
          peakPerimeter = w.perimeter;
          peakDay = day;
        }
      } else {
        inRain = false;
      }

      // Optimal
      if (w.type === 'OPTIMO') {
        optimalDays++;
        if (!inOptimal) { optimalPeriods++; inOptimal = true; }
      } else {
        inOptimal = false;
      }
    }

    // Update UI Stats Cards
    document.getElementById('statDroughtDays').textContent = `${droughtDays} Days`;
    document.getElementById('statDroughtPeriods').textContent = `${droughtPeriods} distinct periods`;

    document.getElementById('statRainDays').textContent = `${rainDays} Days`;
    document.getElementById('statRainPeriods').textContent = `${rainPeriods} distinct periods`;

    document.getElementById('statPeakPerimeter').textContent = `${Math.round(peakPerimeter)} km`;
    document.getElementById('statPeakDay').textContent = `Peak on Day ${peakDay}`;

    document.getElementById('statOptimalDays').textContent = `${optimalDays} Days`;
    document.getElementById('statOptimalPeriods').textContent = `${optimalPeriods} distinct periods`;

    return {
      periodos_sequia: droughtPeriods,
      dias_sequia: droughtDays,
      periodos_lluvia: rainPeriods,
      dias_lluvia: rainDays,
      dia_maximo_lluvia: peakDay,
      perimetro_maximo: Math.round(peakPerimeter * 100) / 100,
      periodos_optimos: optimalPeriods,
      dias_optimos: optimalDays
    };
  }

  // 5. Code Comparison Tabs Handler
  const codeJava = document.getElementById('codeJava');
  const codePython = document.getElementById('codePython');
  const codeTS = document.getElementById('codeTS');
  const tabBtns = document.querySelectorAll('.tab-btn');

  function renderCodeTab(tabKey) {
    if (!CODE_SNIPPETS.java[tabKey]) return;
    codeJava.textContent = CODE_SNIPPETS.java[tabKey];
    codePython.textContent = CODE_SNIPPETS.python[tabKey];
    codeTS.textContent = CODE_SNIPPETS.typescript[tabKey];
  }

  tabBtns.forEach(btn => {
    btn.addEventListener('click', (e) => {
      tabBtns.forEach(b => b.classList.remove('active'));
      e.target.classList.add('active');
      const tabKey = e.target.getAttribute('data-tab');
      renderCodeTab(tabKey);
    });
  });

  // Initial load setup
  updateDay(0);
  compute10YearStats();
  renderCodeTab('domainModel');
});
