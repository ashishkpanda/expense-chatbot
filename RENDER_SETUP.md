# Render.com Deployment Guide

This guide walks you through deploying the Expense Chatbot to Render.com using their free tier.

## Why Render.com?

- ✅ Free tier with Docker support
- ✅ Auto-deploy from GitHub
- ✅ Built-in HTTPS
- ✅ No infrastructure management
- ✅ Persistent disk storage (1GB free)
- ⚠️ Services sleep after 15min inactivity (30-60s cold start)

## Architecture

**Backend**: Docker Web Service (Spring Boot + H2 database)
**Frontend**: Static Site (React/Vite served via CDN)
**Database**: H2 file-based (stored on persistent disk)

---

## Option 1: Blueprint Deploy (Recommended - Easiest)

This uses the `render.yaml` configuration for one-click setup.

### Step 1: Push to GitHub

Ensure your code is pushed to GitHub:
```bash
git add .
git commit -m "Add Render.com deployment configuration"
git push origin main
```

### Step 2: Create Render Account

1. Go to https://render.com
2. Sign up with GitHub (recommended)
3. Authorize Render to access your repositories

### Step 3: Deploy Blueprint

1. Go to https://dashboard.render.com
2. Click **"New"** → **"Blueprint"**
3. Connect your GitHub repository: `expense-chatbot`
4. Render will detect `render.yaml` automatically
5. Set environment variables (see below)
6. Click **"Apply"**

### Step 4: Configure Environment Variables

In the Blueprint setup, you'll need to set:

**Backend Service** (`expense-chatbot-backend`):
- `CORS_ALLOWED_ORIGINS` → Will be auto-filled after frontend deploys
  - Format: `https://expense-chatbot-frontend.onrender.com`

**Frontend Service** (`expense-chatbot-frontend`):
- `VITE_API_BASE_URL` → Will be auto-filled after backend deploys
  - Format: `https://expense-chatbot-backend.onrender.com`

> **Note**: After first deployment, update these URLs in the Render dashboard under each service's Environment settings.

---

## Option 2: Manual Deploy (More Control)

### Backend Setup

1. **Create Web Service**
   - Dashboard → **New** → **Web Service**
   - Connect repository: `expense-chatbot`
   - Name: `expense-chatbot-backend`
   - Runtime: **Docker**
   - Dockerfile Path: `./Dockerfile.backend`
   - Branch: `main`
   - Instance Type: **Free**

2. **Environment Variables**
   ```
   SPRING_PROFILES_ACTIVE=prod
   SPRING_DATASOURCE_URL=jdbc:h2:mem:expensedb
   SPRING_JPA_HIBERNATE_DDL_AUTO=create-drop
   SERVER_PORT=8080
   CORS_ALLOWED_ORIGINS=https://expense-chatbot-frontend.onrender.com
   ```
   
   > ⚠️ **Note**: Free tier uses in-memory H2. Data is lost on restart. For persistence, upgrade to paid plan ($7/month) to add persistent disk.

3. **Health Check**
   - Health Check Path: `/actuator/health`

4. Click **Create Web Service**

### Frontend Setup

1. **Create Static Site**
   - Dashboard → **New** → **Static Site**
   - Connect repository: `expense-chatbot`
   - Name: `expense-chatbot-frontend`
   - Branch: `main`
   - Build Command: `cd frontend && npm ci && npm run build`
   - Publish Directory: `frontend/dist`

2. **Environment Variables**
   ```
   VITE_API_BASE_URL=https://expense-chatbot-backend.onrender.com
   ```

3. **Redirects/Rewrites** (for SPA routing)
   - Add file `frontend/public/_redirects`:
     ```
     /*    /index.html   200
     ```
   
   Or create `render.yaml` routes section (already included)

4. Click **Create Static Site**

---

## Post-Deployment Configuration

### Update CORS Origins

After both services deploy, you'll have URLs like:
- Backend: `https://expense-chatbot-backend.onrender.com`
- Frontend: `https://expense-chatbot-frontend.onrender.com`

1. **Update Backend Environment**:
   - Go to backend service → Environment
   - Update `CORS_ALLOWED_ORIGINS`:
     ```
     https://expense-chatbot-frontend.onrender.com,http://localhost:5173
     ```
   - Save changes (triggers redeploy)

2. **Update Frontend Environment**:
   - Go to frontend service → Environment
   - Verify `VITE_API_BASE_URL` points to backend URL
   - Save if needed

### Update Frontend API Configuration

If using a `vite.config.js` proxy, update [frontend/vite.config.js](frontend/vite.config.js):

```javascript
export default defineConfig({
  // ... existing config
  server: {
    proxy: {
      '/api': {
        target: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
        changeOrigin: true,
      }
    }
  }
})
```

Or update [frontend/src/services/apiClient.js](frontend/src/services/apiClient.js):

```javascript
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
```

---

## Database Persistence

**Free Tier Limitation**: Render's free tier **does NOT support persistent disks**.

Your H2 database will use:
- **In-memory storage**: Data stored in RAM only
- **Data loss on restart**: Database cleared after 15min sleep or redeploy
- **Good for**: Testing, demos, development

**Options for Data Persistence**:

1. **Upgrade to Paid Plan** ($7/month per service)
   - Unlocks persistent disk feature
   - Add disk via: Service Settings → Disks → Add Disk
   - Update `SPRING_DATASOURCE_URL` to: `jdbc:h2:file:/data/expensedb;DB_CLOSE_ON_EXIT=FALSE;AUTO_RECONNECT=TRUE`
   - Set `SPRING_JPA_HIBERNATE_DDL_AUTO=update`

2. **Use External Database** (Free options)
   - **Neon.tech**: Free PostgreSQL (3GB storage)
   - **Supabase**: Free PostgreSQL (500MB storage)
   - **PlanetScale**: Free MySQL (5GB storage)
   - Update Spring dependencies and datasource config

3. **Accept In-Memory** (for MVP/testing)
   - Use current H2 in-memory setup
   - Good enough for initial testing
   - Upgrade later when needed

---

## Custom Domain (Optional)

1. Go to service → **Settings** → **Custom Domains**
2. Add your domain (e.g., `expense.yourdomain.com`)
3. Update DNS with CNAME record
4. Render auto-provisions SSL certificate

---

## CI/CD with GitHub Actions (Optional)

Keep the existing `.github/workflows/deploy.yml` or create a simpler version:

```yaml
name: Deploy to Render

on:
  push:
    branches: [ main ]

jobs:
  notify-render:
    runs-on: ubuntu-latest
    steps:
      - name: Trigger Render Deploy
        run: |
          curl -X POST "${{ secrets.RENDER_DEPLOY_HOOK }}"
```

Get deploy hook from: Service → Settings → Deploy Hook

---

## Monitoring & Logs

### View Logs
- Dashboard → Select service → **Logs** tab
- Real-time streaming
- Filter by severity

### Check Health
```bash
# Backend health
curl https://expense-chatbot-backend.onrender.com/actuator/health

# Frontend
curl https://expense-chatbot-frontend.onrender.com
```

### Metrics
- Dashboard → Service → **Metrics** tab
- CPU, Memory, Request counts
- Free tier has basic metrics

---

## Troubleshooting

### Service won't start
- Check **Logs** for build/runtime errors
- Verify Dockerfile path is correct
- Ensure Java 21 is available (should be via Temurin base image)

### CORS errors
- Verify `CORS_ALLOWED_ORIGINS` includes frontend URL
- Check browser console for exact error
- Ensure URLs use `https://` (not `http://`)

### Database not persisting
- Verify disk is mounted at `/data`
- Check `SPRING_DATASOURCE_URL` uses `file:/data/expensedb`
- View logs for H2 connection errors

### Cold starts (15min sleep)
- Free tier limitation
- Upgrade to paid ($7/month) for always-on
- Or accept 30-60s first-request delay

### Frontend 404 on refresh
- Add `_redirects` file to `frontend/public/`:
  ```
  /*    /index.html   200
  ```
- Or use `render.yaml` routes configuration

---

## Costs

**Free Tier Includes**:
- 750 hours/month build time (enough for most projects)
- Unlimited bandwidth
- 1GB persistent disk per service
- HTTPS/SSL included
- Services sleep after 15min inactivity

**Paid Options** (if needed later):
- **Starter Plan**: $7/month per service
  - Always-on (no sleep)
  - More RAM (512MB → 2GB+)
  - Faster builds

---

## Environment-Specific Settings

### Development (Local)
```properties
spring.datasource.url=jdbc:h2:mem:expensedb
cors.allowed-origins=http://localhost:5173
```

### Production (Render - Free Tier)
```properties
spring.datasource.url=jdbc:h2:mem:expensedb
spring.jpa.hibernate.ddl-auto=create-drop
cors.allowed-origins=https://expense-chatbot-frontend.onrender.com
```

### Production (Render - Paid Tier with Disk)
```properties
spring.datasource.url=jdbc:h2:file:/data/expensedb;DB_CLOSE_ON_EXIT=FALSE;AUTO_RECONNECT=TRUE
spring.jpa.hibernate.ddl-auto=update
cors.allowed-origins=https://expense-chatbot-frontend.onrender.com
```

Create [backend/src/main/resources/application-prod.properties](backend/src/main/resources/application-prod.properties) for production overrides.

---

## Next Steps

1. ✅ Push code to GitHub
2. ✅ Sign up for Render.com
3. ✅ Deploy using Blueprint or Manual setup
4. ✅ Update CORS and API URLs
5. ✅ Test the application
6. 🎉 Share with users!

---

## Useful Links

- **Render Dashboard**: https://dashboard.render.com
- **Render Docs**: https://render.com/docs
- **Status Page**: https://status.render.com
- **Community**: https://community.render.com

---

## Alternative: Keep Synology for Storage

Since your Beestation can't run containers, you could:
- Deploy app to Render (backend + frontend)
- Use Beestation for file storage only (if needed)
- Connect via SMB/NFS for media uploads (future feature)

For now, Render.com with H2 file storage is the simplest path forward! 🚀
