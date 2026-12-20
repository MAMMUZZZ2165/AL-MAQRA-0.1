import React from 'react';

interface OutlinedFieldShellProps {
  label?: string;
  children: React.ReactNode;
  className?: string;
}

/**
 * Material-3 style dark emerald glass outlined input wrapper with notched top label.
 * Matches Personal Information, Donations, 3-Step Course Enrollment, and HOD/Admin forms.
 */
export function OutlinedFieldShell({ label, children, className = '' }: OutlinedFieldShellProps) {
  return (
    <div className={`relative ${className}`}>
      {label && (
        <span className="pointer-events-none absolute -top-2 left-3 z-10 px-1.5 text-[10.5px] font-medium text-[#A9B8AF] bg-[#041810] rounded">
          {label}
        </span>
      )}
      <div className="w-full rounded-[14px] border border-[#E2DBC4]/48 bg-[#03140D]/62 focus-within:border-[#EFE7D0] transition-colors">
        {children}
      </div>
    </div>
  );
}

interface OutlinedInputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  leftIcon?: React.ReactNode;
  rightIcon?: React.ReactNode;
  containerClassName?: string;
}

export function OutlinedInput({
  label,
  leftIcon,
  rightIcon,
  containerClassName = '',
  className = '',
  ...props
}: OutlinedInputProps) {
  return (
    <OutlinedFieldShell label={label} className={containerClassName}>
      <div className="flex items-center gap-2 px-3.5 h-[48px]">
        {leftIcon && <span className="text-[#D9C293] shrink-0">{leftIcon}</span>}
        <input
          {...props}
          className={`w-full bg-transparent text-[13.5px] text-[#F5F2E8] placeholder:text-[#8EA196] focus:outline-none ${className}`}
        />
        {rightIcon && <span className="text-[#D9C293] shrink-0">{rightIcon}</span>}
      </div>
    </OutlinedFieldShell>
  );
}

interface OutlinedSelectProps extends React.SelectHTMLAttributes<HTMLSelectElement> {
  label?: string;
  leftIcon?: React.ReactNode;
  containerClassName?: string;
}

export function OutlinedSelect({
  label,
  leftIcon,
  containerClassName = '',
  className = '',
  children,
  ...props
}: OutlinedSelectProps) {
  return (
    <OutlinedFieldShell label={label} className={containerClassName}>
      <div className="flex items-center gap-2 px-3.5 h-[48px]">
        {leftIcon && <span className="text-[#D9C293] shrink-0">{leftIcon}</span>}
        <select
          {...props}
          className={`w-full bg-transparent text-[13.5px] text-[#F5F2E8] focus:outline-none cursor-pointer ${className}`}
        >
          {children}
        </select>
      </div>
    </OutlinedFieldShell>
  );
}

interface OutlinedTextareaProps extends React.TextareaHTMLAttributes<HTMLTextAreaElement> {
  label?: string;
  containerClassName?: string;
}

export function OutlinedTextarea({
  label,
  containerClassName = '',
  className = '',
  ...props
}: OutlinedTextareaProps) {
  return (
    <OutlinedFieldShell label={label} className={containerClassName}>
      <textarea
        {...props}
        className={`w-full bg-transparent px-3.5 py-3 text-[13px] text-[#F5F2E8] placeholder:text-[#8EA196] focus:outline-none resize-none ${className}`}
      />
    </OutlinedFieldShell>
  );
}

export function CreamToggle({
  checked,
  onChange,
  ariaLabel,
}: {
  checked: boolean;
  onChange: () => void;
  ariaLabel: string;
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={ariaLabel}
      onClick={onChange}
      className={`w-[50px] h-[28px] rounded-full p-[3px] transition-colors cursor-pointer shrink-0 flex items-center ${
        checked
          ? 'bg-[#EFE7D0] justify-end'
          : 'bg-[#082016] border border-[#E2DBC4]/55 justify-start'
      }`}
    >
      <span
        className={`block rounded-full transition-all ${
          checked ? 'w-[22px] h-[22px] bg-[#082015]' : 'w-[18px] h-[18px] bg-[#EFE7D0] ml-0.5'
        }`}
      />
    </button>
  );
}
