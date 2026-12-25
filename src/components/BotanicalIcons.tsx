import React from 'react';
import { CategorySlug } from '../types/nursery';

export function BrandLogoMark({ className = 'w-9 h-9' }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 44 44"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      aria-hidden="true"
    >
      {/* Central stem & gentle roots */}
      <path
        d="M22 38V14"
        stroke="#123D25"
        strokeWidth="2.4"
        strokeLinecap="round"
      />
      <path
        d="M22 36C19.5 36.2 17.6 37.8 16.5 39.2M22 36C24.5 36.2 26.4 37.8 27.5 39.2"
        stroke="#123D25"
        strokeWidth="1.8"
        strokeLinecap="round"
      />
      {/* Top sprout bud */}
      <path
        d="M22 14C22 9.2 18.8 6.4 15.6 5.6C15.5 9.8 18 13.6 22 14Z"
        fill="#1E6B33"
      />
      <path
        d="M22 14C22 9.2 25.2 6.4 28.4 5.6C28.5 9.8 26 13.6 22 14Z"
        fill="#123D25"
      />
      {/* Mid left leaf */}
      <path
        d="M22 23.5C16.2 23.8 10.6 19.8 9 13.6C15.1 13.3 20.5 17 22 23.5Z"
        fill="#1E6B33"
      />
      <path
        d="M21 22.8L13.2 16.8"
        stroke="#FAF7EF"
        strokeWidth="1.2"
        strokeLinecap="round"
      />
      {/* Mid right leaf */}
      <path
        d="M22 23.5C27.8 23.8 33.4 19.8 35 13.6C28.9 13.3 23.5 17 22 23.5Z"
        fill="#123D25"
      />
      <path
        d="M23 22.8L30.8 16.8"
        stroke="#FAF7EF"
        strokeWidth="1.2"
        strokeLinecap="round"
      />
      {/* Lower left small leaf */}
      <path
        d="M22 30.8C17.8 31.1 14 28.4 12.6 24.4C16.8 24.1 20.8 26.5 22 30.8Z"
        fill="#17652F"
      />
      {/* Lower right small leaf */}
      <path
        d="M22 30.8C26.2 31.1 30 28.4 31.4 24.4C27.2 24.1 23.2 26.5 22 30.8Z"
        fill="#123D25"
      />
    </svg>
  );
}

export function LeafSprig({
  className = 'w-7 h-7',
  flip = false,
}: {
  className?: string;
  flip?: boolean;
}) {
  return (
    <svg
      viewBox="0 0 36 32"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      style={flip ? { transform: 'scaleX(-1)' } : undefined}
      aria-hidden="true"
    >
      <path
        d="M21 28C19.5 20.5 14.5 13.5 7 9"
        stroke="#6BA147"
        strokeWidth="1.6"
        strokeLinecap="round"
      />
      <path
        d="M17.5 19.5C11 20.5 5 17 3.5 10.5C10 9.5 15.8 13.2 17.5 19.5Z"
        fill="#83B65C"
      />
      <path
        d="M19.5 19.5C20 12.5 24 6.5 30.5 5C31 11.5 26.8 17.5 19.5 19.5Z"
        fill="#99C76F"
      />
      <path
        d="M19.5 19.5C21.8 14 25.2 9.8 29 7"
        stroke="#5A8C38"
        strokeWidth="1"
        strokeLinecap="round"
        strokeOpacity="0.65"
      />
      <path
        d="M17.5 19.5C12.8 16.5 8.8 13.8 5.5 11.5"
        stroke="#4D7E2D"
        strokeWidth="1"
        strokeLinecap="round"
        strokeOpacity="0.65"
      />
    </svg>
  );
}

export function HeroGreenUnderline({ className = '' }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 185 18"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      preserveAspectRatio="none"
      aria-hidden="true"
    >
      <path
        d="M4 13.5C50 5.5 128 3.2 181 8.5"
        stroke="#56A044"
        strokeWidth="3.6"
        strokeLinecap="round"
      />
    </svg>
  );
}

export function SubtleBrushUnderline({ className = '' }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 120 10"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      preserveAspectRatio="none"
      aria-hidden="true"
    >
      <path
        d="M2 7.5C36 2.8 84 2.2 118 6"
        stroke="#7FB358"
        strokeWidth="2.1"
        strokeLinecap="round"
      />
    </svg>
  );
}

export function TrustSproutIcon({ className = 'w-8 h-8' }: { className?: string }) {
  return (
    <svg viewBox="0 0 36 36" fill="none" className={className} aria-hidden="true">
      <path
        d="M11 21H25L23.2 30.2C23 31 22.3 31.5 21.5 31.5H14.5C13.7 31.5 13 31 12.8 30.2L11 21Z"
        stroke="#17652F"
        strokeWidth="1.9"
        strokeLinejoin="round"
      />
      <path d="M9.5 21H26.5" stroke="#17652F" strokeWidth="1.9" strokeLinecap="round" />
      <path d="M18 21V11.5" stroke="#17652F" strokeWidth="1.9" strokeLinecap="round" />
      <path
        d="M18 14.5C14.2 14.5 11.2 11.8 11 7.8C14.8 7.6 17.8 10.4 18 14.5Z"
        stroke="#17652F"
        strokeWidth="1.8"
        strokeLinejoin="round"
      />
      <path
        d="M18 12.5C21.8 12.5 24.8 9.8 25 5.8C21.2 5.6 18.2 8.4 18 12.5Z"
        stroke="#17652F"
        strokeWidth="1.8"
        strokeLinejoin="round"
      />
    </svg>
  );
}

export function TrustTruckIcon({ className = 'w-9 h-8' }: { className?: string }) {
  return (
    <svg viewBox="0 0 42 36" fill="none" className={className} aria-hidden="true">
      <path
        d="M5 10.5H25V24.5H5V10.5Z"
        stroke="#17652F"
        strokeWidth="1.9"
        strokeLinejoin="round"
      />
      <path
        d="M25 14.5H32.5L37 20V24.5H25V14.5Z"
        stroke="#17652F"
        strokeWidth="1.9"
        strokeLinejoin="round"
      />
      <circle cx="12.5" cy="26" r="3" fill="#F4F0E5" stroke="#17652F" strokeWidth="1.9" />
      <circle cx="30.5" cy="26" r="3" fill="#F4F0E5" stroke="#17652F" strokeWidth="1.9" />
      <path
        d="M13 17.5C13 15.2 15 13.8 17.3 13.8C17.3 16.2 15.5 17.8 13 17.5Z"
        stroke="#17652F"
        strokeWidth="1.4"
        strokeLinejoin="round"
      />
      <path d="M13 19.5V16.8" stroke="#17652F" strokeWidth="1.4" strokeLinecap="round" />
    </svg>
  );
}

export function TrustBookIcon({ className = 'w-8 h-8' }: { className?: string }) {
  return (
    <svg viewBox="0 0 38 36" fill="none" className={className} aria-hidden="true">
      <path
        d="M19 10.5C16 8.5 10.8 8 6 9.5V27.5C10.8 26 16 26.5 19 28.5C22 26.5 27.2 26 32 27.5V9.5C27.2 8 22 8.5 19 10.5Z"
        stroke="#17652F"
        strokeWidth="1.9"
        strokeLinejoin="round"
      />
      <path d="M19 10.5V28.5" stroke="#17652F" strokeWidth="1.9" strokeLinecap="round" />
      <path
        d="M11 15H15.2M11 19H15.2M22.8 15H27M22.8 19H27"
        stroke="#17652F"
        strokeWidth="1.6"
        strokeLinecap="round"
      />
    </svg>
  );
}

export function CategoryIcon({
  slug,
  className = 'w-5 h-5',
}: {
  slug: CategorySlug;
  className?: string;
}) {
  switch (slug) {
    case 'indoor':
      return (
        <svg viewBox="0 0 24 24" fill="none" className={className} aria-hidden="true">
          <path
            d="M3.5 11L12 4L20.5 11V19.5C20.5 20 20.1 20.5 19.5 20.5H4.5C3.9 20.5 3.5 20 3.5 19.5V11Z"
            stroke="#123D25"
            strokeWidth="1.7"
            strokeLinejoin="round"
          />
          <path d="M12 17.5V12.5" stroke="#123D25" strokeWidth="1.6" strokeLinecap="round" />
          <path
            d="M12 14.5C9.8 14.5 8.5 13 8.5 11C10.5 11 11.8 12.2 12 14.5Z"
            stroke="#123D25"
            strokeWidth="1.4"
            strokeLinejoin="round"
          />
          <path
            d="M12 13.5C14.2 13.5 15.5 12 15.5 10C13.5 10 12.2 11.2 12 13.5Z"
            stroke="#123D25"
            strokeWidth="1.4"
            strokeLinejoin="round"
          />
        </svg>
      );
    case 'flowering':
      return (
        <svg viewBox="0 0 24 24" fill="none" className={className} aria-hidden="true">
          <circle cx="12" cy="12" r="2.2" stroke="#123D25" strokeWidth="1.6" />
          <path
            d="M12 5C13.8 5 14.6 7.4 13.8 9.2C15.5 8.2 18 9.1 18.2 10.9C18.4 12.6 16.2 13.6 14.5 13.1C15.6 14.7 14.9 17.3 13.2 17.8C11.6 18.3 10.2 16.6 10.4 14.8C8.8 16.2 6.2 15.9 5.5 14.2C4.8 12.6 6.3 11 8.1 10.9C6.8 9.6 7 7.1 8.7 6.3C10.2 5.6 11.6 6.9 12 8.4"
            stroke="#123D25"
            strokeWidth="1.5"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      );
    case 'low-light':
      return (
        <svg viewBox="0 0 24 24" fill="none" className={className} aria-hidden="true">
          <path
            d="M18.8 14.8A7.5 7.5 0 0 1 9.2 5.2a7.5 7.5 0 1 0 9.6 9.6Z"
            stroke="#123D25"
            strokeWidth="1.7"
            strokeLinejoin="round"
          />
        </svg>
      );
    case 'succulents':
      return (
        <svg viewBox="0 0 24 24" fill="none" className={className} aria-hidden="true">
          <path
            d="M12 19C9.5 19 6 17.2 5 13C7.8 13 10.2 14.8 12 19Z"
            stroke="#123D25"
            strokeWidth="1.6"
            strokeLinejoin="round"
          />
          <path
            d="M12 19C14.5 19 18 17.2 19 13C16.2 13 13.8 14.8 12 19Z"
            stroke="#123D25"
            strokeWidth="1.6"
            strokeLinejoin="round"
          />
          <path
            d="M12 18.8C10 15.2 9.4 10.8 12 5.5C14.6 10.8 14 15.2 12 18.8Z"
            stroke="#123D25"
            strokeWidth="1.6"
            strokeLinejoin="round"
          />
          <path
            d="M9.6 14.5C7.6 12.2 6.8 9.8 7.5 7.8C9.4 8.6 10.8 10.6 11.2 13"
            stroke="#123D25"
            strokeWidth="1.4"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
          <path
            d="M14.4 14.5C16.4 12.2 17.2 9.8 16.5 7.8C14.6 8.6 13.2 10.6 12.8 13"
            stroke="#123D25"
            strokeWidth="1.4"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      );
    case 'medicinal':
      return (
        <svg viewBox="0 0 24 24" fill="none" className={className} aria-hidden="true">
          <path
            d="M4.5 12H19.5C19.5 16.2 16.8 19.5 12 19.5C7.2 19.5 4.5 16.2 4.5 12Z"
            stroke="#123D25"
            strokeWidth="1.7"
            strokeLinejoin="round"
          />
          <path d="M9.5 19.5H14.5" stroke="#123D25" strokeWidth="1.7" strokeLinecap="round" />
          <path d="M14.8 12L17.8 5.2" stroke="#123D25" strokeWidth="1.8" strokeLinecap="round" />
          <path
            d="M9.5 12C9.5 9.8 10.8 8.3 12.8 8.3C12.8 10.5 11.5 12 9.5 12Z"
            stroke="#123D25"
            strokeWidth="1.4"
            strokeLinejoin="round"
          />
        </svg>
      );
  }
}
