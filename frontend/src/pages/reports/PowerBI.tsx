import { useEffect, useRef, useState } from 'react';
import * as pbi from 'powerbi-client';
import { BarChart3, RefreshCw, Settings, ExternalLink, AlertTriangle } from 'lucide-react';

interface PowerBIConfig {
  workspaceId: string;
  reportId: string;
  accessToken?: string;
  embedUrl?: string;
}

// Default configuration - should be moved to environment variables or backend
const DEFAULT_CONFIG: PowerBIConfig = {
  workspaceId: '',
  reportId: '',
  embedUrl: ''
};

export default function PowerBI() {
  const embedContainerRef = useRef<HTMLDivElement>(null);
  const powerBIInstanceRef = useRef<pbi.service.Report | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [config, setConfig] = useState<PowerBIConfig>(DEFAULT_CONFIG);
  const [showConfig, setShowConfig] = useState(false);

  // Load configuration from localStorage or environment
  useEffect(() => {
    const savedConfig = localStorage.getItem('powerbi_config');
    if (savedConfig) {
      try {
        const parsed = JSON.parse(savedConfig);
        setConfig({ ...DEFAULT_CONFIG, ...parsed });
      } catch (e) {
        console.error('Error parsing Power BI config:', e);
      }
    }
  }, []);

  useEffect(() => {
    // Only embed if we have the required configuration
    if (config.workspaceId && config.reportId && config.embedUrl) {
      embedPowerBIReport();
    } else {
      setLoading(false);
      setError('Power BI configuration is missing. Please configure your workspace ID, report ID, and embed URL.');
      setShowConfig(true);
    }

    return () => {
      // Cleanup: reset Power BI instance
      if (powerBIInstanceRef.current) {
        try {
          powerBIInstanceRef.current.reset();
        } catch (e) {
          console.error('Error resetting Power BI:', e);
        }
      }
    };
  }, [config]);

  const embedPowerBIReport = async () => {
    if (!embedContainerRef.current) return;

    try {
      setLoading(true);
      setError(null);

      // Get access token (this should come from your backend API)
      let accessToken = config.accessToken;
      if (!accessToken) {
        // Try to get from backend
        accessToken = await getAccessToken();
      }

      if (!accessToken) {
        // If no token from backend, check if user provided one in config
        // Otherwise, show helpful error message
        if (!config.accessToken) {
          throw new Error('Unable to obtain Power BI access token. Please enter an access token in the configuration panel, or set up backend token generation. See POWERBI_SETUP.md for details.');
        }
        accessToken = config.accessToken;
      }

      // Embed configuration
      const embedConfig: pbi.IEmbedConfiguration = {
        type: 'report',
        id: config.reportId,
        embedUrl: config.embedUrl,
        accessToken: accessToken,
        tokenType: pbi.models.TokenType.Embed,
        settings: {
          panes: {
            filters: { expanded: false, visible: true },
            pageNavigation: { visible: true }
          },
          background: pbi.models.BackgroundType.Transparent,
          navContentPaneEnabled: true
        }
      };

      // Get Power BI service instance
      const powerbi = new pbi.service.Service(
        pbi.factories.hpmFactory,
        pbi.factories.wpmpFactory,
        pbi.factories.routerFactory
      );

      // Embed the report
      const report = powerbi.embed(embedContainerRef.current, embedConfig) as pbi.Report;
      powerBIInstanceRef.current = report;

      // Handle events
      report.on('loaded', () => {
        console.log('Power BI report loaded');
        setLoading(false);
      });

      report.on('error', (event: any) => {
        console.error('Power BI error:', event);
        setError(event.detail?.message || 'An error occurred while loading the Power BI report.');
        setLoading(false);
      });

    } catch (err: any) {
      console.error('Error embedding Power BI report:', err);
      setError(err.message || 'Failed to embed Power BI report. Please check your configuration.');
      setLoading(false);
    }
  };

  // This should call your backend API to get Power BI access token
  const getAccessToken = async (): Promise<string | null> => {
    try {
      const response = await fetch(
        `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'}/powerbi/token?reportId=${config.reportId}&workspaceId=${config.workspaceId}`,
        {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('accessToken') || ''}`,
            'Content-Type': 'application/json'
          }
        }
      );

      if (response.ok) {
        const data = await response.json();
        return data.accessToken || null;
      } else if (response.status === 404 || response.status === 501) {
        // Backend endpoint not implemented yet - this is expected
        console.log('Power BI token endpoint not implemented. Using manual token configuration.');
        return null;
      } else {
        const errorData = await response.json().catch(() => ({ message: 'Unknown error' }));
        console.error('Error fetching Power BI token:', errorData.message || response.statusText);
        return null;
      }
    } catch (error) {
      // Network error or backend not available - expected if backend integration not set up
      console.log('Power BI token endpoint not available. Use manual token configuration in the form below.');
      return null;
    }
  };

  const handleSaveConfig = () => {
    localStorage.setItem('powerbi_config', JSON.stringify(config));
    setShowConfig(false);
    // Reload the report with new configuration
    if (config.workspaceId && config.reportId && config.embedUrl) {
      embedPowerBIReport();
    }
  };

  const openInPowerBI = () => {
    if (config.embedUrl) {
      window.open(config.embedUrl, '_blank');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-neutral-900">Power BI Analytics</h1>
          <p className="text-neutral-600 mt-1">Interactive reports and dashboards</p>
        </div>
        <div className="flex gap-2">
          <button
            onClick={() => setShowConfig(!showConfig)}
            className="flex items-center gap-2 px-4 py-2 border border-neutral-300 rounded-lg hover:bg-neutral-50 transition-colors"
          >
            <Settings className="w-4 h-4" />
            Configure
          </button>
          {config.embedUrl && (
            <button
              onClick={openInPowerBI}
              className="flex items-center gap-2 px-4 py-2 border border-neutral-300 rounded-lg hover:bg-neutral-50 transition-colors"
            >
              <ExternalLink className="w-4 h-4" />
              Open in Power BI
            </button>
          )}
          <button
            onClick={embedPowerBIReport}
            disabled={loading}
            className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
            Refresh
          </button>
        </div>
      </div>

      {/* Configuration Panel */}
      {showConfig && (
        <div className="bg-white rounded-lg border border-neutral-200 p-6">
          <h2 className="text-lg font-semibold mb-4 flex items-center gap-2">
            <Settings className="w-5 h-5" />
            Power BI Configuration
          </h2>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium mb-2">
                Workspace ID <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={config.workspaceId}
                onChange={(e) => setConfig({ ...config, workspaceId: e.target.value })}
                placeholder="e.g., 12345678-1234-1234-1234-123456789012"
                className="w-full px-3 py-2 border border-neutral-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <p className="text-xs text-neutral-500 mt-1">
                Found in Power BI Service → Workspace → Settings → Workspace ID
              </p>
            </div>

            <div>
              <label className="block text-sm font-medium mb-2">
                Report ID <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={config.reportId}
                onChange={(e) => setConfig({ ...config, reportId: e.target.value })}
                placeholder="e.g., 87654321-4321-4321-4321-210987654321"
                className="w-full px-3 py-2 border border-neutral-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <p className="text-xs text-neutral-500 mt-1">
                Found in Power BI Service → Report → File → Embed report → Report URL (GUID)
              </p>
            </div>

            <div>
              <label className="block text-sm font-medium mb-2">
                Embed URL <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                value={config.embedUrl}
                onChange={(e) => setConfig({ ...config, embedUrl: e.target.value })}
                placeholder="https://app.powerbi.com/reportEmbed?config=..."
                className="w-full px-3 py-2 border border-neutral-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <p className="text-xs text-neutral-500 mt-1">
                Found in Power BI Service → Report → File → Embed report → Embed URL
              </p>
            </div>

            <div>
              <label className="block text-sm font-medium mb-2">
                Access Token (Optional - will be fetched from backend if not provided)
              </label>
              <input
                type="password"
                value={config.accessToken || ''}
                onChange={(e) => setConfig({ ...config, accessToken: e.target.value })}
                placeholder="Leave empty to use backend token service"
                className="w-full px-3 py-2 border border-neutral-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>

            <div className="flex gap-3 pt-4 border-t border-neutral-200">
              <button
                onClick={handleSaveConfig}
                className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
              >
                Save Configuration
              </button>
              <button
                onClick={() => setShowConfig(false)}
                className="px-6 py-2 border border-neutral-300 rounded-lg hover:bg-neutral-50 transition-colors"
              >
                Cancel
              </button>
            </div>

            <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mt-4">
              <h3 className="font-semibold text-blue-900 mb-2">How to get Power BI credentials:</h3>
              <ol className="list-decimal list-inside space-y-1 text-sm text-blue-800">
                <li>Log in to <a href="https://app.powerbi.com" target="_blank" rel="noopener noreferrer" className="underline">Power BI Service</a></li>
                <li>Navigate to your workspace and select the report you want to embed</li>
                <li>Click on <strong>File → Embed report → Website or portal</strong></li>
                <li>Copy the <strong>Report ID</strong> and <strong>Embed URL</strong> from the dialog</li>
                <li>For Workspace ID, go to <strong>Workspace Settings → Workspace ID</strong></li>
                <li>Note: You may need to configure authentication via Azure AD or use a service principal</li>
              </ol>
            </div>
          </div>
        </div>
      )}

      {/* Error Message */}
      {error && (
        <div className="bg-red-50 border border-red-200 rounded-lg p-4">
          <div className="flex items-start gap-3">
            <AlertTriangle className="w-5 h-5 text-red-600 flex-shrink-0 mt-0.5" />
            <div>
              <h3 className="font-semibold text-red-900 mb-1">Error Loading Power BI Report</h3>
              <p className="text-sm text-red-800">{error}</p>
            </div>
          </div>
        </div>
      )}

      {/* Loading State */}
      {loading && !error && (
        <div className="bg-white rounded-lg border border-neutral-200 p-12">
          <div className="flex flex-col items-center justify-center">
            <BarChart3 className="w-12 h-12 text-blue-600 mb-4 animate-pulse" />
            <p className="text-neutral-600">Loading Power BI report...</p>
          </div>
        </div>
      )}

      {/* Power BI Embed Container */}
      {!showConfig && !error && (
        <div className="bg-white rounded-lg border border-neutral-200 overflow-hidden">
          <div
            ref={embedContainerRef}
            className="w-full"
            style={{ minHeight: '600px', height: 'calc(100vh - 300px)' }}
          />
        </div>
      )}
    </div>
  );
}
