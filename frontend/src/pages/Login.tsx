import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Eye, EyeOff, ArrowRight, Package, BarChart3, Shield, Info, HelpCircle } from 'lucide-react';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';

export default function Login() {
  const [email, setEmail] = useState('admin@bluewal.com');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [rememberMe, setRememberMe] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');

    // Basic validation
    if (password.length < 6) {
      setError('Password must be at least 6 characters long.');
      return;
    }

    setLoading(true);

    try {
      // Temporarily bypass authentication for development
      // Set dummy token to allow access
      if (rememberMe) {
        // Store token with expiration for 30 days
        const expirationDate = new Date();
        expirationDate.setDate(expirationDate.getDate() + 30);
        localStorage.setItem('tokenExpiration', expirationDate.toISOString());
      }
      localStorage.setItem('accessToken', 'dummy-token-for-development');
      navigate('/dashboard');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Login failed. Please check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex">
      {/* Left Panel - Purple Background */}
      <div className="hidden lg:flex lg:w-1/2 bg-[#461E96] flex-col justify-between p-8 lg:p-12">
        {/* Header */}
        <div>
          <div className="flex items-center gap-3 mb-8">
            <div className="w-10 h-10 bg-white rounded-lg flex items-center justify-center">
              <span className="text-[#461E96] font-bold text-xl">BW</span>
            </div>
            <div>
              <h1 className="text-white font-bold text-xl">BlueWall Drugs</h1>
              <p className="text-white/80 text-xs">Admin and Inventory Management System</p>
            </div>
          </div>

          {/* Main Heading */}
          <h2 className="text-white text-4xl font-bold mb-12 leading-tight">
            Manage Your Pharmacy Inventory with Ease.
          </h2>

          {/* Feature Cards */}
          <div className="space-y-4">
            <div className="bg-white/10 backdrop-blur-sm rounded-xl p-6 border border-white/20">
              <div className="flex items-start gap-4">
                <div className="w-12 h-12 bg-white/20 rounded-lg flex items-center justify-center flex-shrink-0">
                  <Package className="w-6 h-6 text-white" />
                </div>
                <div>
                  <h3 className="text-white font-semibold text-lg mb-1">Inventory Management</h3>
                  <p className="text-white/80 text-sm">Real-time stock tracking.</p>
                </div>
              </div>
            </div>

            <div className="bg-white/10 backdrop-blur-sm rounded-xl p-6 border border-white/20">
              <div className="flex items-start gap-4">
                <div className="w-12 h-12 bg-white/20 rounded-lg flex items-center justify-center flex-shrink-0">
                  <BarChart3 className="w-6 h-6 text-white" />
                </div>
                <div>
                  <h3 className="text-white font-semibold text-lg mb-1">Analytics Dashboard</h3>
                  <p className="text-white/80 text-sm">Comprehensive insights.</p>
                </div>
              </div>
            </div>

            <div className="bg-white/10 backdrop-blur-sm rounded-xl p-6 border border-white/20">
              <div className="flex items-start gap-4">
                <div className="w-12 h-12 bg-white/20 rounded-lg flex items-center justify-center flex-shrink-0">
                  <Shield className="w-6 h-6 text-white" />
                </div>
                <div>
                  <h3 className="text-white font-semibold text-lg mb-1">Compliance Ready</h3>
                  <p className="text-white/80 text-sm">Regulatory adherence.</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Footer */}
        <div className="text-white/70 text-xs">
          © 2026 BlueWall Drugs. All rights reserved. Serving MedBudy (B2C) & MedBiz (B2B).
        </div>
      </div>

      {/* Right Panel - White Background */}
      <div className="flex-1 flex items-center justify-center p-6 bg-white relative">
        {/* Help Icon */}
        <button className="absolute bottom-6 right-6 w-8 h-8 rounded-full border border-neutral-300 flex items-center justify-center hover:bg-neutral-50 transition-colors">
          <HelpCircle className="w-4 h-4 text-neutral-600" />
        </button>

        {/* Login Form Card */}
        <div className="w-full max-w-md">
          <div className="bg-white rounded-2xl border border-neutral-200 shadow-lg p-8">
            {/* Welcome Message */}
            <div className="mb-8">
              <h1 className="text-3xl font-bold text-neutral-900 mb-2">Welcome Back</h1>
              <p className="text-neutral-600">Sign in to access your dashboard</p>
            </div>

            {/* Error Message */}
            {error && (
              <div className="mb-6 p-3 bg-red-50 border border-red-200 text-red-700 rounded-lg text-sm">
                {error}
              </div>
            )}

            <form onSubmit={handleSubmit} className="space-y-6">
              {/* Email Address */}
              <div>
                <Label htmlFor="email" className="text-sm font-medium text-neutral-700 mb-2 block">
                  Email Address
                </Label>
                <Input
                  id="email"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                  disabled={loading}
                  className="w-full"
                  placeholder="Enter your email"
                />
              </div>

              {/* Password */}
              <div>
                <div className="flex items-center justify-between mb-2">
                  <Label htmlFor="password" className="text-sm font-medium text-neutral-700">
                    Password
                  </Label>
                  <button
                    type="button"
                    onClick={(e) => {
                      e.preventDefault();
                      // Forgot password functionality can be added here
                    }}
                    className="text-sm text-[#461E96] hover:underline"
                  >
                    Forgot?
                  </button>
                </div>
                <div className="relative">
                  <Input
                    id="password"
                    type={showPassword ? 'text' : 'password'}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                    disabled={loading}
                    className="w-full pr-10"
                    placeholder="Enter your password"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword(!showPassword)}
                    className="absolute right-3 top-1/2 -translate-y-1/2 text-neutral-400 hover:text-neutral-600 transition-colors"
                  >
                    {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                  </button>
                </div>
              </div>

              {/* Remember Me */}
              <div className="flex items-center">
                <input
                  type="checkbox"
                  id="remember"
                  checked={rememberMe}
                  onChange={(e) => setRememberMe(e.target.checked)}
                  className="w-4 h-4 text-[#461E96] border-neutral-300 rounded focus:ring-[#461E96] focus:ring-2"
                />
                <Label htmlFor="remember" className="ml-2 text-sm text-neutral-600 cursor-pointer">
                  Remember me for 30 days
                </Label>
              </div>

              {/* Info Box */}
              <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 flex items-start gap-3">
                <Info className="w-5 h-5 text-blue-600 flex-shrink-0 mt-0.5" />
                <p className="text-sm text-blue-800">
                  Access email with a password (min 6 characters).
                </p>
              </div>

              {/* Sign In Button */}
              <Button
                type="submit"
                disabled={loading}
                className="w-full bg-[#461E96] hover:bg-[#3a1a7a] text-white h-12 rounded-lg font-medium flex items-center justify-center gap-2 transition-colors"
              >
                {loading ? (
                  'Signing In...'
                ) : (
                  <>
                    Sign In
                    <ArrowRight className="w-4 h-4" />
                  </>
                )}
              </Button>
            </form>

            {/* Contact Admin */}
            <div className="mt-6 text-center text-sm text-neutral-600">
              Don't have an account?{' '}
              <button
                type="button"
                onClick={(e) => {
                  e.preventDefault();
                  // Contact admin functionality can be added here
                  alert('Please contact your system administrator for account access.');
                }}
                className="text-[#461E96] font-medium hover:underline"
              >
                Contact Admin
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
