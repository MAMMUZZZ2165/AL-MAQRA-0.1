import React, { useState } from 'react';
import { Download, Share, X } from 'lucide-react';
import { usePWAInstall } from '../hooks/usePWAInstall';

interface PWAInstallButtonProps {
  variant?: 'compact' | 'pill' | 'drawer';
}

export const PWAInstallButton: React.FC<PWAInstallButtonProps> = ({ variant = 'pill' }) => {
  const { isInstallable, isInstalled, isIOS, install } = usePWAInstall();
  const [showIOSGuide, setShowIOSGuide] = useState(false);

  if (isInstalled) {
    return null;
  }

  if (isInstallable) {
    if (variant === 'compact') {
      return (
        <button
          type="button"
          onClick={() => void install()}
          aria-label="Install ALMAQRA App"
          className="al-btn-cream rounded-full h-9 px-3 text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer shrink-0"
        >
          <Download className="w-3.5 h-3.5" />
          <span>Install</span>
        </button>
      );
    }

    if (variant === 'drawer') {
      return (
        <button
          type="button"
          onClick={() => void install()}
          className="w-full al-btn-cream rounded-[20px] px-3.5 py-2.5 min-h-[48px] flex items-center justify-center gap-2 text-[13px] font-semibold cursor-pointer shadow-sm"
        >
          <Download className="w-4 h-4" />
          <span>Install ALMAQRA App</span>
        </button>
      );
    }

    return (
      <button
        type="button"
        onClick={() => void install()}
        className="al-btn-cream rounded-full h-10 px-4 text-xs font-semibold inline-flex items-center gap-2 cursor-pointer shrink-0"
      >
        <Download className="w-3.5 h-3.5" />
        <span>Install App</span>
      </button>
    );
  }

  if (isIOS) {
    return (
      <>
        {variant === 'drawer' ? (
          <button
            type="button"
            onClick={() => setShowIOSGuide(true)}
            className="w-full al-btn-outline rounded-[20px] px-3.5 py-2.5 min-h-[48px] flex items-center justify-center gap-2 text-[13px] font-medium cursor-pointer"
          >
            <Share className="w-4 h-4 text-[#EFE7D0]" />
            <span>Install on iPhone / iPad</span>
          </button>
        ) : (
          <button
            type="button"
            onClick={() => setShowIOSGuide(true)}
            className="al-btn-outline rounded-full h-9 px-3 text-xs font-medium inline-flex items-center gap-1.5 cursor-pointer shrink-0"
          >
            <Download className="w-3.5 h-3.5 text-[#EFE7D0]" />
            <span>Install</span>
          </button>
        )}

        {showIOSGuide && (
          <div
            className="fixed inset-0 z-[70] flex items-center justify-center bg-[#010A06]/80 backdrop-blur-sm p-4"
            role="dialog"
            aria-modal="true"
            aria-label="Install ALMAQRA on iOS"
          >
            <div className="al-card w-full max-w-[348px] rounded-[26px] p-5 space-y-4 border border-[#EFE7D0]/50">
              <div className="flex items-start justify-between gap-3">
                <div className="flex items-center gap-3">
                  <img
                    src="/assets/al_maqra_logo.png"
                    alt="ALMAQRA"
                    className="w-11 h-11 rounded-full border border-[#EFE7D0]/70 object-cover"
                  />
                  <div>
                    <h3 className="font-display text-base font-semibold text-[#F5F2E8]">
                      Install ALMAQRA
                    </h3>
                    <p className="text-[11px] text-[#A9B8AF]">Add to iPhone / iPad Home Screen</p>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => setShowIOSGuide(false)}
                  aria-label="Close install guide"
                  className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>

              <ol className="space-y-2.5 text-xs text-[#DCE5DF] leading-relaxed">
                <li className="al-card-inner rounded-2xl p-3">
                  1. Tap the <strong className="text-[#EFE7D0]">Share</strong> button in your Safari toolbar.
                </li>
                <li className="al-card-inner rounded-2xl p-3">
                  2. Scroll down and tap <strong className="text-[#EFE7D0]">Add to Home Screen</strong>, then tap <strong className="text-[#EFE7D0]">Add</strong>.
                </li>
              </ol>

              <button
                type="button"
                onClick={() => setShowIOSGuide(false)}
                className="w-full al-btn-cream rounded-full h-10 text-xs font-semibold cursor-pointer"
              >
                Got it
              </button>
            </div>
          </div>
        )}
      </>
    );
  }

  return null;
};
