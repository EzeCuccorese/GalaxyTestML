# Solar System Weather Prediction System (Python Implementation)

Python 3.9+ implementation of the Solar System Weather Prediction project using Clean Architecture, SOLID principles, FastAPI, and Pydantic.

## Project Structure

```
python/
├── pyproject.toml
├── requirements.txt
├── src/
│   └── weather_system/
│       ├── api/                # REST API layer (FastAPI & Uvicorn)
│       │   └── app.py
│       ├── application/        # Application services & Batch Simulation Job
│       │   ├── service.py
│       │   └── simulation.py
│       ├── domain/             # Core domain models & predictor service
│       │   ├── models.py
│       │   └── service.py
│       └── infrastructure/     # Data storage (In-memory repository)
│           └── repository.py
└── tests/                      # Unit & integration tests (100% coverage)
    ├── test_api.py
    ├── test_application.py
    ├── test_domain.py
    └── test_infrastructure.py
```

## Setup & Testing

1. **Install dependencies**:
   ```bash
   pip install -r requirements.txt
   ```

2. **Run Tests & Verify 100% Coverage**:
   ```bash
   pytest --cov=weather_system --cov-report=term-missing
   ```

3. **Run API Server locally**:
   ```bash
   uvicorn weather_system.api.app:app --reload
   ```

## REST API Endpoints

- **GET `/clima?dia=566`**: Returns weather prediction for day 566.
  ```json
  {"dia": 566, "clima": "lluvia"}
  ```
- **GET `/clima/stat`**: Returns 10-year summary statistics.
