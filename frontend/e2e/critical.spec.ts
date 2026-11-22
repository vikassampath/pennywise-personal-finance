import { test, expect } from '@playwright/test'

test('login page is accessible', async ({ page }) => {
  await page.goto('/login')
  await expect(page.getByRole('heading', { name: 'Sign in' })).toBeVisible()
  await expect(page.getByRole('link', { name: 'Create an account' })).toBeVisible()
})

test('protected route redirects unauthenticated users', async ({ page }) => {
  await page.goto('/transactions')
  await expect(page).toHaveURL(/\/login/)
})

test('registration validation is visible', async ({ page }) => {
  await page.goto('/register')
  await page.getByRole('button', { name: 'Create account' }).click()
  await expect(page.getByText('Enter your name.')).toBeVisible()
})

test('React Router fallbacks render protected routes', async ({ page }) => {
  await page.goto('/analytics')
  await expect(page).toHaveURL(/\/login/)
  await page.goto('/reports')
  await expect(page).toHaveURL(/\/login/)
})

test('register and login through the container API', async ({ page }) => {
  const suffix = `${Date.now()}`
  const email = `phase9-browser-${suffix}@example.test`
  const password = `P9Browser${suffix}!Aa7`
  await page.goto('/register')
  await page.getByLabel('Full name').fill('Phase 9 Browser User')
  await page.getByLabel('Email').fill(email)
  await page.getByLabel('Password').fill(password)
  const registerResponsePromise = page.waitForResponse(response =>
    response.url().includes('/api/v1/auth/register'))
  await page.getByRole('button', { name: 'Create account' }).click()
  const registerResponse = await registerResponsePromise
  expect(registerResponse.status()).toBe(200)
  await expect(page).toHaveURL('/')
  await expect(page.getByText(email)).toBeVisible()
})
