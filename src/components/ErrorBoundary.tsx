import React from 'react';
import { RefreshCw, ShieldAlert } from 'lucide-react';

interface ErrorBoundaryState {
  hasError: boolean;
  message: string;
}

export class ErrorBoundary extends React.Component<
  { children: React.ReactNode },
  ErrorBoundaryState
> {
  constructor(props: { children: React.ReactNode }) {
    super(props);
    this.state = { hasError: false, message: '' };
  }

  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    return {
      hasError: true,
      message: error?.message || 'An unexpected error occurred.',
    };
  }

  componentDidCatch(error: Error) {
    console.error('Al Maqra ErrorBoundary caught:', error);
  }

  render() {
    if (this.state.hasError) {
      let friendly = 'Something interrupted your session. Please reload to continue.';
      if (this.state.message.includes('Missing or insufficient permissions')) {
        friendly = 'Access permissions check blocked an operation. Please sign in or reload.';
      }
      return (
        <div className="min-h-screen relative flex items-center justify-center p-6 text-[#F5F2E8]">
          <div className="silk-canvas" aria-hidden="true" />
          <div className="relative z-10 al-card rounded-[28px] p-6 max-w-md w-full text-center space-y-4">
            <div className="w-14 h-14 mx-auto rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
              <ShieldAlert className="w-6 h-6" />
            </div>
            <h1 className="font-display text-xl font-semibold text-[#F5F2E8]">
              Session Interrupted
            </h1>
            <p className="text-xs text-[#C8D4CC] leading-relaxed">{friendly}</p>
            <button
              type="button"
              onClick={() => window.location.reload()}
              className="w-full al-btn-cream rounded-full h-11 text-xs inline-flex items-center justify-center gap-2 cursor-pointer"
            >
              <RefreshCw className="w-4 h-4" />
              <span>Reload Al Maqra</span>
            </button>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}
