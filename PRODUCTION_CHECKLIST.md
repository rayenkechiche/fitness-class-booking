# Production Checklist
- [ ] Configure `GymPostgresDS` on WildFly using environment/vault secrets.
- [ ] Verify `fitnessProdPU` uses `hibernate.hbm2ddl.auto=validate` (never `update`).
- [ ] Confirm `target/` and `.env` are excluded via `.gitignore`.
- [ ] Run `.\mvnw.cmd clean package -DargLine="-Dnet.bytebuddy.experimental=true"` and deploy WAR.