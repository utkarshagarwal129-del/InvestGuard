# InvestGuard Web - Deployment Guide

## 🚀 Deploy to Vercel (Recommended)

Vercel is the easiest way to deploy your Next.js application.

### Prerequisites

1. **Node.js**: Version 18 or higher
2. **Git**: For version control
3. **Vercel Account**: Sign up at [vercel.com](https://vercel.com)

### Method 1: Vercel CLI (Recommended)

1. **Install Vercel CLI**:
   ```bash
   npm install -g vercel
   ```

2. **Navigate to Project Directory**:
   ```bash
   cd InvestGuard-Web
   ```

3. **Deploy**:
   ```bash
   vercel
   ```

4. **Follow the Interactive Setup**:
   - Link to existing project or create new
   - Choose your scope (personal/team)
   - Confirm project settings

5. **Production Deployment**:
   ```bash
   vercel --prod
   ```

### Method 2: GitHub Integration

1. **Push to GitHub**:
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin https://github.com/yourusername/investguard-web.git
   git push -u origin main
   ```

2. **Connect to Vercel**:
   - Go to [vercel.com/dashboard](https://vercel.com/dashboard)
   - Click "New Project"
   - Import from GitHub
   - Select your repository

3. **Configure Build Settings**:
   - Framework Preset: Next.js
   - Build Command: `npm run build`
   - Output Directory: Leave default
   - Install Command: `npm install`

### Environment Variables

Set these in Vercel dashboard under Project Settings > Environment Variables:

```env
NODE_ENV=production
NEXT_PUBLIC_APP_NAME=InvestGuard
```

## 🔧 Alternative Deployment Options

### Netlify

1. **Build Command**: `npm run build`
2. **Publish Directory**: `.next`
3. **Environment Variables**: Same as Vercel

### Railway

1. **Connect GitHub Repository**
2. **Set Build Command**: `npm run build`
3. **Set Start Command**: `npm start`

### DigitalOcean App Platform

1. **Connect Repository**
2. **Select Node.js**
3. **Build Command**: `npm run build`
4. **Run Command**: `npm start`

## 📊 Post-Deployment Checklist

### ✅ Verify Deployment

1. **Homepage Loads**: Check main page loads correctly
2. **Analyzer Works**: Test scam detection functionality
3. **Examples Function**: Verify example buttons work
4. **Mobile Responsive**: Test on mobile devices
5. **Performance**: Run Lighthouse audit

### ✅ Domain Configuration (Optional)

1. **Custom Domain**: Add your domain in Vercel dashboard
2. **SSL Certificate**: Automatically provided by Vercel
3. **DNS Configuration**: Update DNS records as instructed

### ✅ Monitoring Setup

1. **Vercel Analytics**: Enable in project settings
2. **Error Tracking**: Monitor deployment logs
3. **Performance**: Check Core Web Vitals

## 🚨 Troubleshooting

### Common Issues

**Build Failures**:
```bash
# Clear cache and reinstall
rm -rf node_modules package-lock.json
npm install
npm run build
```

**TypeScript Errors**:
```bash
# Check TypeScript configuration
npx tsc --noEmit
```

**CSS Issues**:
```bash
# Rebuild Tailwind
npm run build
```

### Debug Commands

```bash
# Local development
npm run dev

# Production build locally
npm run build
npm start

# Lint check
npm run lint
```

## 🔄 CI/CD Pipeline

### GitHub Actions (Optional)

Create `.github/workflows/deploy.yml`:

```yaml
name: Deploy to Vercel
on:
  push:
    branches: [main]
jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-node@v2
        with:
          node-version: '18'
      - run: npm install
      - run: npm run build
      - uses: amondnet/vercel-action@v20
        with:
          vercel-token: ${{ secrets.VERCEL_TOKEN }}
          vercel-org-id: ${{ secrets.ORG_ID }}
          vercel-project-id: ${{ secrets.PROJECT_ID }}
```

## 🎯 Performance Optimization

### Pre-deployment Optimization

1. **Image Optimization**: Use Next.js Image component
2. **Code Splitting**: Automatic with Next.js
3. **Bundle Analysis**: 
   ```bash
   npm install @next/bundle-analyzer
   ANALYZE=true npm run build
   ```

### Post-deployment Monitoring

1. **Vercel Analytics**: Monitor real user metrics
2. **Lighthouse CI**: Automated performance testing
3. **Error Boundaries**: Handle runtime errors gracefully

## 📱 Mobile Optimization

### Testing Checklist

- [ ] Responsive design works on all screen sizes
- [ ] Touch targets are appropriately sized
- [ ] Text is readable without zooming
- [ ] Forms work correctly on mobile keyboards
- [ ] Loading states are clear

### PWA Features (Optional)

Add Progressive Web App capabilities:

```bash
npm install next-pwa
```

## 🔐 Security Considerations

### Production Security

1. **HTTPS**: Automatically enabled on Vercel
2. **Content Security Policy**: Configure in `next.config.js`
3. **Environment Variables**: Never expose secrets in client code
4. **Rate Limiting**: Consider implementing for API routes

### Privacy Compliance

1. **No Data Storage**: Content is analyzed client-side only
2. **No Analytics Tracking**: Unless explicitly configured
3. **GDPR Compliance**: Add privacy policy if needed

## 📞 Support

### Deployment Issues

1. **Vercel Support**: Check Vercel documentation
2. **GitHub Issues**: Report bugs and get help
3. **Community**: Join Next.js Discord for help

### Success Metrics

Monitor these metrics post-deployment:
- Page load times < 2 seconds
- Lighthouse score > 90
- Zero deployment errors
- 99.9% uptime

---

**🎉 Congratulations! Your InvestGuard web application is now live and protecting users from financial scams worldwide.**